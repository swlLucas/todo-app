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
import com.todo.service.AdminService;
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

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
@Import(SecurityConfig.class)
class AdminControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockitoBean AdminService adminService;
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

    // ── GET /admin/users ──────────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void listUsers_asAdmin_returns200() throws Exception {
        List<AuthDto.UserInfo> users = List.of(
                new AuthDto.UserInfo(1L, "alice", "alice@test.com", null, "guest"),
                new AuthDto.UserInfo(2L, "bob", "bob@test.com", null, "admin")
        );
        when(adminService.listAllUsers()).thenReturn(users);

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].username").value("alice"))
                .andExpect(jsonPath("$.data[1].username").value("bob"));
    }

    @Test
    void listUsers_noAuth_returns401() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "GUEST")
    void listUsers_asGuest_returns403() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }

    // ── PATCH /admin/users/{id}/role ──────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateRole_asAdmin_returns200() throws Exception {
        doNothing().when(adminService).updateRole(1L, "admin");

        mockMvc.perform(patch("/admin/users/1/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("role", "admin"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("角色已更新"));

        verify(adminService).updateRole(1L, "admin");
    }

    @Test
    void updateRole_noAuth_returns401() throws Exception {
        mockMvc.perform(patch("/admin/users/1/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("role", "admin"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "GUEST")
    void updateRole_asGuest_returns403() throws Exception {
        mockMvc.perform(patch("/admin/users/1/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("role", "admin"))))
                .andExpect(status().isForbidden());
    }
}
