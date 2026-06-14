package com.todo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.config.SecurityConfig;
import com.todo.dto.AuthDto;
import com.todo.mapper.AnimeMapper;
import com.todo.mapper.AuditLogMapper;
import com.todo.mapper.FileObjectMapper;
import com.todo.mapper.InviteCodeMapper;
import com.todo.mapper.NotificationMapper;
import com.todo.mapper.SubTaskMapper;
import com.todo.mapper.TagMapper;
import com.todo.mapper.TaskImageMapper;
import com.todo.mapper.TaskLinkMapper;
import com.todo.mapper.TaskMapper;
import com.todo.mapper.TaskTemplateMapper;
import com.todo.mapper.UserMapper;
import com.todo.mapper.UserWechatBindingMapper;
import com.todo.mapper.UserWechatSubscriptionMapper;
import com.todo.security.JwtUtil;
import com.todo.security.UserAccessGuard;
import com.todo.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockitoBean AuthService authService;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean UserAccessGuard userAccessGuard;
    @MockitoBean JwtDecoder jwtDecoder;
    @MockitoBean StringRedisTemplate redis;

    // @MapperScan 会在 WebMvcTest 上下文中注册所有 Mapper，需逐一 mock 以提供 bean
    @MockitoBean UserMapper userMapper;
    @MockitoBean TaskMapper taskMapper;
    @MockitoBean TaskImageMapper taskImageMapper;
    @MockitoBean TaskLinkMapper taskLinkMapper;
    @MockitoBean AnimeMapper animeMapper;
    @MockitoBean TagMapper tagMapper;
    @MockitoBean SubTaskMapper subTaskMapper;
    @MockitoBean AuditLogMapper auditLogMapper;
    @MockitoBean FileObjectMapper fileObjectMapper;
    @MockitoBean InviteCodeMapper inviteCodeMapper;
    @MockitoBean NotificationMapper notificationMapper;
    @MockitoBean TaskTemplateMapper taskTemplateMapper;
    @MockitoBean UserWechatBindingMapper userWechatBindingMapper;
    @MockitoBean UserWechatSubscriptionMapper userWechatSubscriptionMapper;

    // ── POST /auth/register ───────────────────────────────────────────────────

    @Test
    void register_validRequest_returns200() throws Exception {
        AuthDto.UserInfo userInfo = new AuthDto.UserInfo(1L, "alice", "alice@test.com", null, "guest");
        AuthDto.TokenResponse tokenResponse = new AuthDto.TokenResponse("access", "refresh", 3600, userInfo);
        when(authService.register(any())).thenReturn(tokenResponse);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBody("alice", "alice@test.com", "pass123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("access"))
                .andExpect(jsonPath("$.data.user.username").value("alice"));
    }

    @Test
    void register_blankUsername_returns400() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBody("", "alice@test.com", "pass123"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_shortUsername_returns400() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBody("ab", "alice@test.com", "pass123"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_invalidEmail_returns400() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBody("alice", "not-an-email", "pass123"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_shortPassword_returns400() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBody("alice", "alice@test.com", "abc"))))
                .andExpect(status().isBadRequest());
    }

    // ── POST /auth/login ──────────────────────────────────────────────────────

    @Test
    void login_validRequest_returns200() throws Exception {
        AuthDto.UserInfo userInfo = new AuthDto.UserInfo(1L, "alice", "alice@test.com", null, "guest");
        AuthDto.TokenResponse tokenResponse = new AuthDto.TokenResponse("access", "refresh", 3600, userInfo);
        when(authService.login(any())).thenReturn(tokenResponse);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginBody("alice", "pass123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("access"));
    }

    @Test
    void login_blankUsername_returns400() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginBody("", "pass123"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_blankPassword_returns400() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginBody("alice", ""))))
                .andExpect(status().isBadRequest());
    }

    // ── POST /auth/logout ─────────────────────────────────────────────────────

    @Test
    void logout_withBearerToken_returns200() throws Exception {
        mockMvc.perform(post("/auth/logout")
                        .header("Authorization", "Bearer some-token"))
                .andExpect(status().isOk());

        verify(authService).logout("some-token");
    }

    @Test
    void logout_withoutToken_returns200() throws Exception {
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isOk());

        verify(authService, never()).logout(any());
    }

    // ── GET /auth/me ──────────────────────────────────────────────────────────

    @Test
    void me_noAuth_returns401() throws Exception {
        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private record RegisterBody(String username, String email, String password) {}
    private record LoginBody(String username, String password) {}

    private RegisterBody registerBody(String u, String e, String p) {
        return new RegisterBody(u, e, p);
    }

    private LoginBody loginBody(String u, String p) {
        return new LoginBody(u, p);
    }
}
