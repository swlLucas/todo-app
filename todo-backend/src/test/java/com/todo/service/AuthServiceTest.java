package com.todo.service;

import com.todo.dto.AuthDto;
import com.todo.entity.User;
import com.todo.exception.BusinessException;
import com.todo.exception.UnauthorizedException;
import com.todo.mapper.UserMapper;
import com.todo.security.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserMapper userMapper;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtUtil jwtUtil;
    @Mock StringRedisTemplate redis;
    @Mock ValueOperations<String, String> valueOps;
    @Mock AuditService auditService;
    @InjectMocks AuthService authService;

    @BeforeEach
    void setup() {
        // @Value not processed in pure Mockito; inject manually
        ReflectionTestUtils.setField(authService, "registrationOpenDefault", true);
        ReflectionTestUtils.setField(authService, "inviteRequiredDefault", false);
        ReflectionTestUtils.setField(authService, "frontendBaseUrl", "https://todo.example.com/app/");
        ReflectionTestUtils.setField(authService, "localPasswordEnabled", true);
        lenient().when(redis.opsForValue()).thenReturn(valueOps);
        lenient().when(jwtUtil.generateAccessToken(any(), any(), any())).thenReturn("access-token");
        lenient().when(jwtUtil.generateRefreshToken(any(), any())).thenReturn("refresh-token");
        lenient().when(jwtUtil.getAccessTokenExpireSeconds()).thenReturn(3600L);
    }

    // ── register ─────────────────────────────────────────────────────────────

    @Test
    void register_success() {
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(passwordEncoder.encode(any())).thenReturn("encoded");

        AuthDto.TokenResponse result = authService.register(registerReq("alice", "alice@test.com", "pass123"));

        assertThat(result.getAccessToken()).isEqualTo("access-token");
        assertThat(result.getUser().getUsername()).isEqualTo("alice");
        verify(userMapper).insert(any(User.class));
    }

    @Test
    void register_duplicateUsername_throws() {
        when(userMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> authService.register(registerReq("alice", "alice@test.com", "pass123")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户名已存在");
    }

    @Test
    void register_duplicateEmail_throws() {
        when(userMapper.selectCount(any())).thenReturn(0L, 1L); // username OK, email duplicate

        assertThatThrownBy(() -> authService.register(registerReq("alice", "alice@test.com", "pass123")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("邮箱已被注册");
    }

    // ── login ─────────────────────────────────────────────────────────────────

    @Test
    void login_success() {
        User user = user(1L, "alice", "alice@test.com", "encoded", "guest");
        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("pass123", "encoded")).thenReturn(true);

        AuthDto.TokenResponse result = authService.login(loginReq("alice", "pass123"));

        assertThat(result.getUser().getUsername()).isEqualTo("alice");
        assertThat(result.getUser().getRole()).isEqualTo("guest");
    }

    @Test
    void login_wrongPassword_throws() {
        User user = user(1L, "alice", "alice@test.com", "encoded", "guest");
        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches(any(), any())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginReq("alice", "wrong")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void login_userNotFound_throws() {
        when(userMapper.selectOne(any())).thenReturn(null);

        assertThatThrownBy(() -> authService.login(loginReq("nobody", "pass123")))
                .isInstanceOf(UnauthorizedException.class);
    }

    // ── refresh ───────────────────────────────────────────────────────────────

    @Test
    void refresh_success() {
        String token = "valid-refresh";
        User user = user(1L, "alice", "alice@test.com", "encoded", "guest");

        when(jwtUtil.isValid(token)).thenReturn(true);
        when(jwtUtil.getType(token)).thenReturn("refresh");
        when(jwtUtil.getUserId(token)).thenReturn(1L);
        when(valueOps.get(AuthService.REFRESH_KEY + 1L)).thenReturn(token);
        when(userMapper.selectById(1L)).thenReturn(user);

        AuthDto.TokenResponse result = authService.refresh(token);

        assertThat(result.getAccessToken()).isEqualTo("access-token");
    }

    @Test
    void refresh_invalidToken_throws() {
        when(jwtUtil.isValid("bad")).thenReturn(false);

        assertThatThrownBy(() -> authService.refresh("bad"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void refresh_wrongType_throws() {
        when(jwtUtil.isValid("tok")).thenReturn(true);
        when(jwtUtil.getType("tok")).thenReturn("access");

        assertThatThrownBy(() -> authService.refresh("tok"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void refresh_notInRedis_throws() {
        when(jwtUtil.isValid("tok")).thenReturn(true);
        when(jwtUtil.getType("tok")).thenReturn("refresh");
        when(jwtUtil.getUserId("tok")).thenReturn(1L);
        when(valueOps.get(AuthService.REFRESH_KEY + 1L)).thenReturn(null);

        assertThatThrownBy(() -> authService.refresh("tok"))
                .isInstanceOf(UnauthorizedException.class);
    }

    // ── logout ────────────────────────────────────────────────────────────────

    @Test
    void logout_validToken_blacklistsAndDeletesRefresh() {
        String token = "valid-access";
        Claims claims = mock(Claims.class);

        when(jwtUtil.isValid(token)).thenReturn(true);
        when(jwtUtil.parse(token)).thenReturn(claims);
        when(claims.get("uid")).thenReturn("1");
        when(claims.getExpiration()).thenReturn(new Date(System.currentTimeMillis() + 3_600_000));

        authService.logout(token);

        verify(redis).delete(AuthService.REFRESH_KEY + "1");
        verify(valueOps).set(eq(AuthService.BLACKLIST_KEY + token), eq("1"), anyLong(), eq(TimeUnit.MILLISECONDS));
    }

    @Test
    void logout_invalidToken_doesNothing() {
        when(jwtUtil.isValid("bad")).thenReturn(false);

        assertThatCode(() -> authService.logout("bad")).doesNotThrowAnyException();
        verify(redis, never()).delete(anyString());
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    @Test
    void forgotPassword_usesConfiguredFrontendBaseUrl() {
        User user = user(7L, "alice", "alice@test.com", "encoded", "user");
        when(userMapper.selectOne(any())).thenReturn(user);

        AuthDto.ForgotPasswordRequest req = new AuthDto.ForgotPasswordRequest();
        req.setEmail("alice@test.com");

        AuthDto.ForgotPasswordResponse result = authService.forgotPassword(req);

        assertThat(result.getResetUrl()).startsWith("https://todo.example.com/app/reset-password?token=");
        verify(valueOps).set(startsWith(AuthService.RESET_TOKEN_KEY), eq("7"), eq(15L), eq(TimeUnit.MINUTES));
    }

    private AuthDto.RegisterRequest registerReq(String username, String email, String password) {
        AuthDto.RegisterRequest req = new AuthDto.RegisterRequest();
        req.setUsername(username);
        req.setEmail(email);
        req.setPassword(password);
        return req;
    }

    private AuthDto.LoginRequest loginReq(String username, String password) {
        AuthDto.LoginRequest req = new AuthDto.LoginRequest();
        req.setUsername(username);
        req.setPassword(password);
        return req;
    }

    private User user(Long id, String username, String email, String password, String role) {
        return User.builder().id(id).username(username).email(email).password(password).role(role).build();
    }
}
