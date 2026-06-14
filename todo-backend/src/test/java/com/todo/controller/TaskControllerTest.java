package com.todo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.config.SecurityConfig;
import com.todo.dto.TaskDto;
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
import com.todo.security.AuthUser;
import com.todo.security.JwtUtil;
import com.todo.security.UserAccessGuard;
import com.todo.service.RateLimitService;
import com.todo.service.TaskMutationService;
import com.todo.service.TaskQueryService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
@Import(SecurityConfig.class)
class TaskControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockitoBean TaskQueryService    queryService;
    @MockitoBean TaskMutationService mutationService;
    @MockitoBean RateLimitService    rateLimitService;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean UserAccessGuard userAccessGuard;
    @MockitoBean JwtDecoder jwtDecoder;
    @MockitoBean StringRedisTemplate redis;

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

    // ── helpers ───────────────────────────────────────────────────────────────

    private record CreateBody(String text, LocalDate taskDate, Boolean isSports,
                              Integer calories, Integer duration, List<Long> tagIds) {}
    private CreateBody createBody() {
        return new CreateBody("新任务", LocalDate.of(2026, 5, 10),
                true, 200, 45, List.of(1L));
    }

    private record UpdateBody(String text) {}
    private UpdateBody updateBody() {
        return new UpdateBody("更新文本");
    }

    private record CopyBody(LocalDate taskDate) {}
    private CopyBody copyBody() {
        return new CopyBody(LocalDate.of(2026, 5, 20));
    }

    private record LinkedAnimeBody(Integer currentEp) {}
    private LinkedAnimeBody linkedAnimeBody() {
        return new LinkedAnimeBody(6);
    }

    private record BulkBody(List<Long> taskIds, String action) {}
    private BulkBody bulkBody() {
        return new BulkBody(List.of(1L, 2L), "complete");
    }

    // ══════════════════════════════════════════════════════
    //  已认证用户测试
    // ══════════════════════════════════════════════════════

    @Nested
    class Authenticated {

        @BeforeEach
        void setupAuth() {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            new AuthUser(1L, "testuser", "user"), null,
                            List.of(new SimpleGrantedAuthority("ROLE_USER"))));
        }

        @AfterEach
        void cleanup() {
            SecurityContextHolder.clearContext();
        }

        @Test
        void list_withDefaultParams_returnsPage() throws Exception {
            when(queryService.list(anyLong(), anyString(), isNull(), isNull(),
                    isNull(), isNull(), anyInt(), anyInt()))
                    .thenReturn(new TaskDto.PageResult(List.of(), 0, 0, 50, 0));

            mockMvc.perform(get("/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200));
        }

        @Test
        void list_withFilters_passesParameters() throws Exception {
            when(queryService.list(anyLong(), eq("done"), isNull(), isNull(),
                    eq("keyword"), eq(5L), eq(1), eq(20)))
                    .thenReturn(new TaskDto.PageResult(List.of(), 0, 1, 20, 0));

            mockMvc.perform(get("/tasks")
                            .param("filter", "done")
                            .param("keyword", "keyword")
                            .param("tagId", "5")
                            .param("page", "1")
                            .param("size", "20"))
                    .andExpect(status().isOk());
        }

        @Test
        void list_withKeyword_ignoresDateRange() throws Exception {
            when(queryService.list(anyLong(), anyString(), isNull(), isNull(),
                    eq("keyword"), isNull(), eq(0), eq(50)))
                    .thenReturn(new TaskDto.PageResult(List.of(), 0, 0, 50, 0));

            mockMvc.perform(get("/tasks")
                            .param("keyword", "keyword")
                            .param("startDate", "2026-05-01")
                            .param("endDate", "2026-05-10"))
                    .andExpect(status().isOk());
        }

        @Test
        void dates_returnsDateList() throws Exception {
            when(queryService.listDates(anyLong()))
                    .thenReturn(List.of(LocalDate.of(2026, 5, 1)));

            mockMvc.perform(get("/tasks/dates"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0]").value("2026-05-01"));
        }

        @Test
        void dayStats_withDate_returnsStats() throws Exception {
            when(queryService.dayStats(anyLong(), any(LocalDate.class)))
                    .thenReturn(new TaskDto.DayStats(LocalDate.of(2026, 5, 10), 2, 500, 90, 3));

            mockMvc.perform(get("/tasks/day-stats")
                            .param("date", "2026-05-10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.totalIceCream").value(2))
                    .andExpect(jsonPath("$.data.totalCalories").value(500));
        }

        @Test
        void sportsStats_returnsAggregated() throws Exception {
            when(queryService.totalSportsStats(anyLong()))
                    .thenReturn(new TaskDto.DayStats(null, 10, 5000, 600, 20));

            mockMvc.perform(get("/tasks/sports-stats"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.totalCalories").value(5000));
        }

        @Test
        void stats_returnsCounts() throws Exception {
            when(queryService.stats(anyLong()))
                    .thenReturn(new TaskDto.TaskStats(10, 7, 3));

            mockMvc.perform(get("/tasks/stats"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.total").value(10))
                    .andExpect(jsonPath("$.data.active").value(7))
                    .andExpect(jsonPath("$.data.done").value(3));
        }

        @Test
        void get_existingId_returnsTask() throws Exception {
            TaskDto.TaskResponse taskResp = TaskDto.TaskResponse.builder()
                    .id(1L).text("测试").done(false).build();
            when(queryService.get(anyLong(), eq(1L))).thenReturn(taskResp);

            mockMvc.perform(get("/tasks/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.text").value("测试"));
        }

        @Test
        void create_validBody_returnsCreated() throws Exception {
            TaskDto.TaskResponse taskResp = TaskDto.TaskResponse.builder()
                    .id(1L).text("新任务").done(false).build();
            when(mutationService.create(anyLong(), any())).thenReturn(taskResp);

            mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createBody())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("创建成功"))
                    .andExpect(jsonPath("$.data.id").value(1));
        }

        @Test
        void create_blankText_returns400() throws Exception {
            mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    new CreateBody("", null, null, null, null, null))))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void update_validBody_returnsUpdated() throws Exception {
            TaskDto.TaskResponse taskResp = TaskDto.TaskResponse.builder()
                    .id(1L).text("更新文本").done(false).build();
            when(mutationService.update(anyLong(), eq(1L), any())).thenReturn(taskResp);

            mockMvc.perform(put("/tasks/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateBody())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("更新成功"));
        }

        @Test
        void toggle_returnsUpdated() throws Exception {
            TaskDto.TaskResponse taskResp = TaskDto.TaskResponse.builder()
                    .id(1L).text("测试").done(true).build();
            when(mutationService.toggle(anyLong(), eq(1L))).thenReturn(taskResp);

            mockMvc.perform(patch("/tasks/1/toggle"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.done").value(true));
        }

        @Test
        void updateLinkedAnime_validBody_returnsUpdated() throws Exception {
            TaskDto.TaskResponse taskResp = TaskDto.TaskResponse.builder()
                    .id(1L).text("测试").build();
            when(mutationService.updateLinkedAnime(anyLong(), eq(1L), any())).thenReturn(taskResp);

            mockMvc.perform(patch("/tasks/1/linked-anime")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(linkedAnimeBody())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("已同步到番剧"));
        }

        @Test
        void delete_existingId_returnsSuccess() throws Exception {
            doNothing().when(mutationService).delete(anyLong(), eq(1L));

            mockMvc.perform(delete("/tasks/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("已删除"));
        }

        @Test
        void clearCompleted_returnsDeletedCount() throws Exception {
            when(mutationService.clearCompleted(anyLong())).thenReturn(3);

            mockMvc.perform(delete("/tasks/completed"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.deleted").value(3));
        }

        @Test
        void restore_returnsRestoredTask() throws Exception {
            TaskDto.TaskResponse taskResp = TaskDto.TaskResponse.builder()
                    .id(1L).text("恢复的任务").done(false).build();
            when(mutationService.restore(anyLong(), eq(1L))).thenReturn(taskResp);

            mockMvc.perform(post("/tasks/1/restore"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("已恢复"));
        }

        @Test
        void copy_validBody_returnsCopiedTask() throws Exception {
            TaskDto.TaskResponse taskResp = TaskDto.TaskResponse.builder()
                    .id(2L).text("复制任务").done(false).build();
            when(mutationService.copyToDate(anyLong(), eq(1L), any(LocalDate.class))).thenReturn(taskResp);

            mockMvc.perform(post("/tasks/1/copy")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(copyBody())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("已复制"));
        }

        @Test
        void copy_nullDate_returns400() throws Exception {
            mockMvc.perform(post("/tasks/1/copy")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of())))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void search_withQuery_returnsResults() throws Exception {
            when(queryService.searchByFullText(anyLong(), eq("测试"), eq(0), eq(20)))
                    .thenReturn(TaskDto.SearchResult.builder()
                            .items(List.of()).total(1).query("测试").maxRank(0.5).build());

            mockMvc.perform(get("/tasks/search")
                            .param("q", "测试"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.total").value(1));
        }

        @Test
        void bulk_validRequest_returnsAffected() throws Exception {
            when(mutationService.bulkAction(anyLong(), any())).thenReturn(2);
            doNothing().when(mutationService).pushBulkSync(anyLong(), anyString());

            mockMvc.perform(post("/tasks/bulk")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(bulkBody())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.affected").value(2));
        }
    }

    // ══════════════════════════════════════════════════════
    //  Auth Guard Tests
    // ══════════════════════════════════════════════════════

    @Test
    void list_noAuth_returns401() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_noAuth_returns401() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createBody())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void delete_noAuth_returns401() throws Exception {
        mockMvc.perform(delete("/tasks/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_asGuest_returns403() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        new AuthUser(2L, "guestuser", "guest"), null,
                        List.of(new SimpleGrantedAuthority("ROLE_GUEST"))));
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createBody())))
                .andExpect(status().isForbidden());
    }

    @Test
    void list_asGuest_returns200() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        new AuthUser(2L, "guestuser", "guest"), null,
                        List.of(new SimpleGrantedAuthority("ROLE_GUEST"))));
        when(queryService.list(anyLong(), anyString(), isNull(), isNull(),
                isNull(), isNull(), anyInt(), anyInt()))
                .thenReturn(new TaskDto.PageResult(List.of(), 0, 0, 50, 0));

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk());
    }
}
