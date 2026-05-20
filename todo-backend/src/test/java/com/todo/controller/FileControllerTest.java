package com.todo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.config.SecurityConfig;
import com.todo.mapper.AnimeMapper;
import com.todo.mapper.AuditLogMapper;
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
import com.todo.security.AuthUser;
import com.todo.security.JwtUtil;
import com.todo.service.FileStorageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FileController.class)
@Import(SecurityConfig.class)
class FileControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockitoBean FileStorageService fileStorageService;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean StringRedisTemplate redis;

    // @MapperScan("com.todo.mapper") registers all mapper beans
    @MockitoBean UserMapper userMapper;
    @MockitoBean TaskMapper taskMapper;
    @MockitoBean TaskImageMapper taskImageMapper;
    @MockitoBean TaskLinkMapper taskLinkMapper;
    @MockitoBean AnimeMapper animeMapper;
    @MockitoBean TagMapper tagMapper;
    @MockitoBean SubTaskMapper subTaskMapper;
    @MockitoBean AuditLogMapper auditLogMapper;
    @MockitoBean InviteCodeMapper inviteCodeMapper;
    @MockitoBean NotificationMapper notificationMapper;
    @MockitoBean TaskTemplateMapper taskTemplateMapper;
    @MockitoBean UserWechatBindingMapper userWechatBindingMapper;
    @MockitoBean UserWechatSubscriptionMapper userWechatSubscriptionMapper;

    // ══════════════════════════════════════════════════════
    //  POST /files/upload
    // ══════════════════════════════════════════════════════

    @Test
    @WithMockUser(roles = "USER")
    void upload_validFile_returnsStoredFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", "image/jpeg", new byte[1024]);
        when(fileStorageService.store(any()))
                .thenReturn(new FileStorageService.StoredFile(
                        "https://oss.example.com/photo.jpg", "photo.jpg", 1024L));

        mockMvc.perform(multipart("/files/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url").value("https://oss.example.com/photo.jpg"))
                .andExpect(jsonPath("$.data.filename").value("photo.jpg"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void upload_noFile_returns500() throws Exception {
        // MissingServletRequestPartException is not handled by GlobalExceptionHandler → 500
        mockMvc.perform(multipart("/files/upload"))
                .andExpect(status().is5xxServerError());
    }

    // ══════════════════════════════════════════════════════
    //  POST /files/upload-batch
    // ══════════════════════════════════════════════════════

    @Test
    @WithMockUser(roles = "USER")
    void uploadBatch_multipleFiles_returnsAll() throws Exception {
        MockMultipartFile f1 = new MockMultipartFile(
                "files", "a.jpg", "image/jpeg", new byte[100]);
        MockMultipartFile f2 = new MockMultipartFile(
                "files", "b.png", "image/png", new byte[200]);

        when(fileStorageService.storeAll(anyList()))
                .thenReturn(List.of(
                        new FileStorageService.StoredFile("https://oss.example.com/a.jpg", "a.jpg", 100L),
                        new FileStorageService.StoredFile("https://oss.example.com/b.png", "b.png", 200L)));

        mockMvc.perform(multipart("/files/upload-batch").file(f1).file(f2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].filename").value("a.jpg"))
                .andExpect(jsonPath("$.data[1].filename").value("b.png"));
    }

    // ══════════════════════════════════════════════════════
    //  POST /files/presign
    // ══════════════════════════════════════════════════════

    @Test
    @WithMockUser(roles = "USER")
    void presign_validUrl_returnsPresignedUrl() throws Exception {
        when(taskImageMapper.countOwnedActiveByUrl("https://oss.example.com/photo.jpg", 100L))
                .thenReturn(1);
        when(fileStorageService.generatePresignedUrl("https://oss.example.com/photo.jpg"))
                .thenReturn("https://oss.example.com/photo.jpg?signature=abc");

        mockMvc.perform(post("/files/presign")
                        .with(authentication(authUser()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("url", "https://oss.example.com/photo.jpg"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url").value("https://oss.example.com/photo.jpg?signature=abc"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void presign_unownedUrl_returns403() throws Exception {
        when(taskImageMapper.countOwnedActiveByUrl("https://oss.example.com/photo.jpg", 100L))
                .thenReturn(0);

        mockMvc.perform(post("/files/presign")
                        .with(authentication(authUser()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("url", "https://oss.example.com/photo.jpg"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("无权访问该文件"));

        verify(fileStorageService, never()).generatePresignedUrl(anyString());
    }

    @Test
    @WithMockUser(roles = "USER")
    void presign_nullUrl_returnsNull() throws Exception {
        when(fileStorageService.generatePresignedUrl(null)).thenReturn(null);

        mockMvc.perform(post("/files/presign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url").doesNotExist());
    }

    // ══════════════════════════════════════════════════════
    //  Auth Guard Tests
    // ══════════════════════════════════════════════════════

    @Test
    void upload_noAuth_returns401() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", "image/jpeg", new byte[1024]);
        mockMvc.perform(multipart("/files/upload").file(file))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "GUEST")
    void upload_asGuest_returns403() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", "image/jpeg", new byte[1024]);
        mockMvc.perform(multipart("/files/upload").file(file))
                .andExpect(status().isForbidden());
    }

    private UsernamePasswordAuthenticationToken authUser() {
        return new UsernamePasswordAuthenticationToken(
                new AuthUser(100L, "testuser", "user"),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
