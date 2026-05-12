package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.todo.dto.AuthDto;
import com.todo.entity.User;
import com.todo.exception.BusinessException;
import com.todo.exception.NotFoundException;
import com.todo.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    public static final String DISABLED_USERS_KEY = "app:disabled:users";

    private final UserMapper userMapper;
    private final StringRedisTemplate redis;
    private final AuditService auditService;

    /** 查询所有用户列表（不含密码） */
    public List<AuthDto.UserInfo> listAllUsers() {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                .orderByAsc(User::getCreatedAt))
                .stream()
                .map(u -> new AuthDto.UserInfo(
                        u.getId(), u.getUsername(), u.getEmail(),
                        u.getAvatarUrl(), u.getRole(),
                        u.getEnabled() == null || u.getEnabled()))
                .collect(Collectors.toList());
    }

    /** 修改用户角色 */
    public void updateRole(Long userId, String role) {
        if (!"admin".equals(role) && !"user".equals(role) && !"guest".equals(role)) {
            throw new BusinessException("角色值非法，只允许 admin / user / guest");
        }
        User user = userMapper.selectById(userId);
        if (user == null) throw new NotFoundException("用户不存在");
        user.setRole(role);
        userMapper.updateById(user);
    }

    /** 禁用账户：DB 标记 + Redis 快速拦截 + 清理 refresh token */
    public void disableUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new NotFoundException("用户不存在");
        user.setEnabled(false);
        userMapper.updateById(user);
        redis.opsForSet().add(DISABLED_USERS_KEY, userId.toString());
        redis.delete("auth:refresh:" + userId);
        auditService.log(null, null, "USER_DISABLE", "USER", userId,
                "{\"target\":\"" + user.getUsername() + "\"}", null);
    }

    /** 启用账户 */
    public void enableUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new NotFoundException("用户不存在");
        user.setEnabled(true);
        userMapper.updateById(user);
        redis.opsForSet().remove(DISABLED_USERS_KEY, userId.toString());
        auditService.log(null, null, "USER_ENABLE", "USER", userId,
                "{\"target\":\"" + user.getUsername() + "\"}", null);
    }
}
