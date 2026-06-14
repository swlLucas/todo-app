package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.todo.dto.AuthDto;
import com.todo.dto.WechatDto;
import com.todo.dto.WechatMpDto;
import com.todo.entity.User;
import com.todo.entity.UserWechatBinding;
import com.todo.exception.BusinessException;
import com.todo.exception.NotFoundException;
import com.todo.exception.UnauthorizedException;
import com.todo.mapper.UserMapper;
import com.todo.mapper.UserWechatBindingMapper;
import com.todo.security.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final UserWechatBindingMapper wechatBindingMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redis;
    private final InviteCodeService inviteCodeService;
    private final AuditService auditService;
    private final WechatApiService wechatApiService;
    private final MailService mailService;

    public static final String REFRESH_KEY           = "auth:refresh:";
    public static final String BLACKLIST_KEY          = "jwt:blacklist:";
    public static final String REG_OPEN_REDIS_KEY     = "app:settings:registration:open";
    public static final String INVITE_MODE_REDIS_KEY  = "app:settings:invite:required";
    public static final String RESET_TOKEN_KEY        = "reset:token:";

    private static final long RESET_TOKEN_TTL_MINUTES = 15;

    @Value("${app.registration.open:true}")
    private boolean registrationOpenDefault;

    @Value("${app.registration.invite-required:false}")
    private boolean inviteRequiredDefault;

    @Value("${app.frontend-base-url:http://localhost:5173}")
    private String frontendBaseUrl;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.auth.local-password-enabled:true}")
    private boolean localPasswordEnabled;

    /** 注册是否开放（优先读 Redis，不存在则用配置默认值） */
    public boolean isRegistrationOpen() {
        String v = redis.opsForValue().get(REG_OPEN_REDIS_KEY);
        return v == null ? registrationOpenDefault : "true".equals(v);
    }

    public void setRegistrationOpen(boolean open) {
        redis.opsForValue().set(REG_OPEN_REDIS_KEY, open ? "true" : "false");
    }

    public boolean isInviteRequired() {
        String v = redis.opsForValue().get(INVITE_MODE_REDIS_KEY);
        return v == null ? inviteRequiredDefault : "true".equals(v);
    }

    public void setInviteRequired(boolean required) {
        redis.opsForValue().set(INVITE_MODE_REDIS_KEY, required ? "true" : "false");
    }

    @Transactional
    public AuthDto.TokenResponse register(AuthDto.RegisterRequest req) {
        requireLocalPasswordEnabled();
        if (!isRegistrationOpen()) {
            throw new BusinessException("注册已关闭，请联系管理员");
        }
        if (isInviteRequired()) {
            if (req.getInviteCode() == null || req.getInviteCode().isBlank()) {
                throw new BusinessException("注册需要邀请码");
            }
            // 先校验格式，注册成功后再消费（consume 在 insert 之后）
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername())) > 0) {
            throw new BusinessException("用户名已存在");
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getEmail, req.getEmail())) > 0) {
            throw new BusinessException("邮箱已被注册");
        }
        // 邀请码预校验（抛异常则整体回滚，不插入用户）
        if (isInviteRequired()) {
            inviteCodeService.validateOnly(req.getInviteCode());
        }
        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role("user")
                .build();
        userMapper.insert(user);
        if (isInviteRequired()) {
            inviteCodeService.consume(req.getInviteCode(), user.getId());
        }
        log.info("New user registered: {}", user.getUsername());
        auditService.log(user.getId(), user.getUsername(), "REGISTER", "USER", user.getId(), null, null);
        return issueTokens(user);
    }

    public AuthDto.TokenResponse login(AuthDto.LoginRequest req) {
        requireLocalPasswordEnabled();
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, req.getUsername())
                .or()
                .eq(User::getEmail, req.getUsername()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            auditService.log(null, req.getUsername(), "LOGIN_FAIL", "USER", null,
                    "{\"reason\":\"bad credentials\"}", null);
            throw new UnauthorizedException("用户名或密码错误");
        }
        if (user.getEnabled() != null && !user.getEnabled()) {
            auditService.log(user.getId(), user.getUsername(), "LOGIN_FAIL", "USER", user.getId(),
                    "{\"reason\":\"account disabled\"}", null);
            throw new UnauthorizedException("账户已被禁用，请联系管理员");
        }
        auditService.log(user.getId(), user.getUsername(), "LOGIN", "USER", user.getId(), null, null);
        return issueTokens(user);
    }

    public AuthDto.TokenResponse refresh(String refreshToken) {
        requireLocalPasswordEnabled();
        if (!jwtUtil.isValid(refreshToken)) throw new UnauthorizedException("refresh token 无效");
        if (!"refresh".equals(jwtUtil.getType(refreshToken))) throw new UnauthorizedException("不是 refresh token");

        Long userId = jwtUtil.getUserId(refreshToken);
        String stored = redis.opsForValue().get(REFRESH_KEY + userId);
        if (stored == null || !stored.equals(refreshToken)) throw new UnauthorizedException("refresh token 已失效");

        User user = userMapper.selectById(userId);
        if (user == null) throw new UnauthorizedException("用户不存在");
        return issueTokens(user);
    }

    public void logout(String accessToken) {
        if (accessToken == null || !jwtUtil.isValid(accessToken)) return;
        Claims claims = jwtUtil.parse(accessToken);
        Long userId = Long.valueOf(claims.get("uid").toString());
        redis.delete(REFRESH_KEY + userId);
        Date exp = claims.getExpiration();
        long ttl = exp.getTime() - System.currentTimeMillis();
        if (ttl > 0) redis.opsForValue().set(BLACKLIST_KEY + accessToken, "1", ttl, TimeUnit.MILLISECONDS);
    }

    @Transactional
    public AuthDto.UserInfo updateAvatar(Long userId, String avatarUrl) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new NotFoundException("用户不存在");
        user.setAvatarUrl(avatarUrl);
        userMapper.updateById(user);
        String role = user.getRole() != null ? user.getRole() : "guest";
        return new AuthDto.UserInfo(user.getId(), user.getUsername(), user.getEmail(), user.getAvatarUrl(), role);
    }

    /**
     * 忘记密码：校验邮箱 → 生成 token → 存入 Redis（15 分钟有效）
     * 返回重置链接（开发环境可直接使用，生产环境应改为邮件发送）
     */
    public AuthDto.ForgotPasswordResponse forgotPassword(AuthDto.ForgotPasswordRequest req) {
        requireLocalPasswordEnabled();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getEmail, req.getEmail()));
        if (user == null) {
            // 安全考虑：不明确告知邮箱是否存在，防止枚举
            log.info("Password reset requested for non-existent email: {}", req.getEmail());
            return new AuthDto.ForgotPasswordResponse(
                    "如果该邮箱已注册，您将收到重置密码的链接", null);
        }

        // 生成 UUID token 并存入 Redis
        String token = UUID.randomUUID().toString().replace("-", "");
        redis.opsForValue().set(RESET_TOKEN_KEY + token,
                String.valueOf(user.getId()),
                RESET_TOKEN_TTL_MINUTES, TimeUnit.MINUTES);

        String resetUrl = frontendBaseUrl.replaceAll("/+$", "") + "/reset-password?token=" + token;

        if (mailEnabled) {
            mailService.sendResetEmail(user.getEmail(), user.getUsername(), resetUrl);
            return new AuthDto.ForgotPasswordResponse(
                    "如果该邮箱已注册，您将收到重置密码的链接", null);
        } else {
            // 开发模式：链接写日志并在响应中返回，方便本地调试
            log.info("[DEV] Password reset URL for {} : {}", user.getUsername(), resetUrl);
            return new AuthDto.ForgotPasswordResponse(
                    "如果该邮箱已注册，您将收到重置密码的链接", resetUrl);
        }
    }

    /**
     * 重置密码：校验 token → 更新密码 → 删除 token
     */
    @Transactional
    public void resetPassword(AuthDto.ResetPasswordRequest req) {
        requireLocalPasswordEnabled();
        String key = RESET_TOKEN_KEY + req.getToken();
        String userIdStr = redis.opsForValue().get(key);
        if (userIdStr == null) {
            throw new BusinessException("重置链接已失效或不存在，请重新申请");
        }

        Long userId = Long.valueOf(userIdStr);
        User user = userMapper.selectById(userId);
        if (user == null) {
            // 理论上不会发生，但兜底处理
            redis.delete(key);
            throw new BusinessException("用户不存在");
        }

        // 更新密码
        userMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<User>()
                        .eq(User::getId, userId)
                        .set(User::getPassword, passwordEncoder.encode(req.getPassword())));

        // 删除已使用的 token
        redis.delete(key);

        // 清除该用户的 refresh token（强制所有设备重新登录）
        redis.delete(REFRESH_KEY + userId);

        // 将当前有效的 access token 加入黑名单（如果还有效）
        // 由于 access token 无法在此处获取，用户下次请求时 refresh 会失败，自动跳转登录

        auditService.log(userId, user.getUsername(), "RESET_PASSWORD", "USER", userId, null, null);
        log.info("Password reset successful for user: {}", user.getUsername());
    }

    @Transactional
    public void changePassword(Long userId, AuthDto.ChangePasswordRequest req) {
        requireLocalPasswordEnabled();
        User user = userMapper.selectById(userId);
        if (user == null) throw new NotFoundException("用户不存在");
        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new UnauthorizedException("原密码错误");
        }
        userMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<User>()
                        .eq(User::getId, userId)
                        .set(User::getPassword, passwordEncoder.encode(req.getNewPassword())));
        redis.delete(REFRESH_KEY + userId);
        auditService.log(userId, user.getUsername(), "CHANGE_PASSWORD", "USER", userId, null, null);
    }

    /**
     * 微信小程序登录：code 换 openid → 查找或创建用户 → 签发 JWT。
     * 首次登录自动创建账号，后续可在"我的"页面补充邮箱密码以支持 Web 登录。
     */
    @Transactional
    public WechatDto.LoginResponse loginByWechat(String code, String nickname, String avatarUrl) {
        WechatApiService.WechatSession session = wechatApiService.code2Session(code);
        return loginByWechatOpenid(session.openid(), "miniprogram",
                nickname, avatarUrl, session.unionid());
    }

    /**
     * 公众号网页授权登录：code 换 access_token + openid → 查找或创建用户 → 签发 JWT。
     */
    @Transactional
    public WechatMpDto.LoginResponse loginByWechatMp(String code) {
        WechatApiService.WechatMpToken mpToken = wechatApiService.mpCode2Token(code);

        // 尝试获取用户信息（需要 snsapi_userinfo scope）
        String nickname = null;
        String avatarUrl = null;
        try {
            WechatApiService.WechatMpUserInfo userInfo =
                    wechatApiService.getMpUserInfo(mpToken.accessToken(), mpToken.openid());
            if (userInfo != null) {
                nickname = userInfo.nickname();
                avatarUrl = userInfo.avatarUrl();
            }
        } catch (Exception e) {
            log.debug("WeChat MP userinfo not available (likely snsapi_base scope): {}", e.getMessage());
        }

        WechatDto.LoginResponse miniResp = loginByWechatOpenid(
                mpToken.openid(), "mp", nickname, avatarUrl, null);

        return new WechatMpDto.LoginResponse(
                miniResp.getToken(), miniResp.isNewUser(), nickname, avatarUrl);
    }

    /**
     * 核心方法：根据 openid + appType 查找或创建用户，签发 JWT。
     */
    private WechatDto.LoginResponse loginByWechatOpenid(
            String openid, String appType, String nickname, String avatarUrl, String unionid) {

        // 查找已有的微信绑定（按 openid + appType 匹配）
        UserWechatBinding binding = wechatBindingMapper.selectOne(
                new LambdaQueryWrapper<UserWechatBinding>()
                        .eq(UserWechatBinding::getOpenid, openid)
                        .eq(UserWechatBinding::getAppType, appType));

        if (binding != null) {
            User user = userMapper.selectById(binding.getUserId());
            if (user == null) {
                // 绑定记录指向的用户已被删除，清理脏数据
                wechatBindingMapper.deleteById(binding.getId());
                throw new BusinessException("关联账号异常，请重新登录");
            }
            if (user.getEnabled() != null && !user.getEnabled()) {
                throw new UnauthorizedException("账户已被禁用，请联系管理员");
            }
            // 更新微信昵称和头像（如果提供了新值）
            if (nickname != null || avatarUrl != null) {
                boolean needUpdate = false;
                if (nickname != null && !nickname.equals(binding.getNickname())) {
                    binding.setNickname(nickname);
                    needUpdate = true;
                }
                if (avatarUrl != null && !avatarUrl.equals(binding.getAvatarUrl())) {
                    binding.setAvatarUrl(avatarUrl);
                    needUpdate = true;
                }
                if (needUpdate) {
                    wechatBindingMapper.updateById(binding);
                }
            }
            auditService.log(user.getId(), user.getUsername(), "WECHAT_LOGIN", "USER", user.getId(), null, null);
            return new WechatDto.LoginResponse(issueTokens(user), false, false);
        }

        // 新用户：自动创建账号
        String generatedUsername = "wx_" + openid.substring(Math.max(0, openid.length() - 12));
        // 确保用户名唯一
        int suffix = 1;
        String username = generatedUsername;
        while (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username)) > 0) {
            username = generatedUsername + suffix;
            suffix++;
        }

        User user = User.builder()
                .username(username)
                .email(null)  // 微信用户初始无邮箱
                .password(passwordEncoder.encode(UUID.randomUUID().toString())) // 随机密码，防止空密码登录
                .role("user")
                .avatarUrl(avatarUrl)
                .build();
        userMapper.insert(user);

        UserWechatBinding newBinding = UserWechatBinding.builder()
                .userId(user.getId())
                .openid(openid)
                .appType(appType)
                .unionid(unionid)
                .nickname(nickname)
                .avatarUrl(avatarUrl)
                .build();
        wechatBindingMapper.insert(newBinding);

        log.info("New user registered via WeChat {}: {} (openid={})", appType, username, openid);
        auditService.log(user.getId(), username, "WECHAT_REGISTER", "USER", user.getId(), null, null);
        return new WechatDto.LoginResponse(issueTokens(user), true, false);
    }

    /**
     * 已登录用户绑定微信：将当前账号与微信 openid 关联。
     */
    @Transactional
    public void bindWechat(Long userId, String code) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new NotFoundException("用户不存在");

        // 检查是否已绑定
        if (wechatBindingMapper.selectCount(
                new LambdaQueryWrapper<UserWechatBinding>().eq(UserWechatBinding::getUserId, userId)) > 0) {
            throw new BusinessException("账号已绑定微信，请先解绑");
        }

        WechatApiService.WechatSession session = wechatApiService.code2Session(code);

        // 检查 openid 是否已被其他账号绑定
        if (wechatBindingMapper.selectCount(
                new LambdaQueryWrapper<UserWechatBinding>().eq(UserWechatBinding::getOpenid, session.openid())) > 0) {
            throw new BusinessException("该微信已绑定其他账号");
        }

        UserWechatBinding binding = UserWechatBinding.builder()
                .userId(userId)
                .openid(session.openid())
                .appType("miniprogram")
                .unionid(session.unionid())
                .build();
        wechatBindingMapper.insert(binding);

        // 如果用户还没有头像，尝试同步微信头像
        if (user.getAvatarUrl() == null || user.getAvatarUrl().isBlank()) {
            // 头像需由前端通过 wx.getUserProfile 获取后单独上传，此处仅记录绑定关系
        }

        log.info("User {} bound WeChat: openid={}", user.getUsername(), session.openid());
        auditService.log(userId, user.getUsername(), "WECHAT_BIND", "USER", userId, null, null);
    }

    /**
     * 解绑微信：删除绑定记录，不影响用户账号。
     */
    @Transactional
    public void unbindWechat(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new NotFoundException("用户不存在");

        int deleted = wechatBindingMapper.delete(
                new LambdaQueryWrapper<UserWechatBinding>().eq(UserWechatBinding::getUserId, userId));
        if (deleted == 0) {
            throw new BusinessException("账号未绑定微信");
        }

        log.info("User {} unbound WeChat", user.getUsername());
        auditService.log(userId, user.getUsername(), "WECHAT_UNBIND", "USER", userId, null, null);
    }

    /**
     * 查询当前用户的微信绑定状态。
     */
    public WechatDto.BindingStatus getBindingStatus(Long userId) {
        UserWechatBinding binding = wechatBindingMapper.selectOne(
                new LambdaQueryWrapper<UserWechatBinding>().eq(UserWechatBinding::getUserId, userId));
        if (binding == null) {
            return new WechatDto.BindingStatus(false, null, null);
        }
        return new WechatDto.BindingStatus(true, binding.getNickname(), binding.getAvatarUrl());
    }

    private AuthDto.TokenResponse issueTokens(User user) {
        String role    = user.getRole() != null ? user.getRole() : "guest";
        String access  = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), role);
        String refresh = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());
        redis.opsForValue().set(REFRESH_KEY + user.getId(), refresh, 7, TimeUnit.DAYS);
        AuthDto.UserInfo info = new AuthDto.UserInfo(user.getId(), user.getUsername(), user.getEmail(), user.getAvatarUrl(), role);
        return new AuthDto.TokenResponse(access, refresh, jwtUtil.getAccessTokenExpireSeconds(), info);
    }

    private void requireLocalPasswordEnabled() {
        if (!localPasswordEnabled) {
            throw new BusinessException(403, "Local password authentication is disabled");
        }
    }
}
