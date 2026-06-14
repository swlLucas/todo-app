package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.todo.dto.TaskDto;
import com.todo.entity.Anime;
import com.todo.entity.Task;
import com.todo.entity.Tag;
import com.todo.exception.BusinessException;
import com.todo.exception.NotFoundException;
import com.todo.mapper.AnimeMapper;
import com.todo.mapper.SubTaskMapper;
import com.todo.mapper.TagMapper;
import com.todo.mapper.TaskImageMapper;
import com.todo.mapper.TaskLinkMapper;
import com.todo.mapper.TaskMapper;
import com.todo.security.AuthUser;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskMutationServiceTest {

    @Mock TaskMapper      taskMapper;
    @Mock TaskImageMapper imageMapper;
    @Mock TaskLinkMapper  linkMapper;
    @Mock SubTaskMapper   subTaskMapper;
    @Mock AnimeMapper     animeMapper;
    @Mock TagMapper       tagMapper;
    @Mock SseService      sseService;
    @Mock AuditService    auditService;

    TaskQueryService    queryService;
    TaskMutationService mutationService;

    private static final Long USER_ID = 100L;
    private static final Long TASK_ID = 1L;

    @BeforeAll
    static void initMybatisPlus() {
        org.apache.ibatis.session.Configuration config = new org.apache.ibatis.session.Configuration();
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(config, "");
        assistant.setCurrentNamespace(Task.class.getName());
        TableInfoHelper.initTableInfo(assistant, Task.class);
        assistant = new MapperBuilderAssistant(config, "");
        assistant.setCurrentNamespace(Anime.class.getName());
        TableInfoHelper.initTableInfo(assistant, Anime.class);
        assistant = new MapperBuilderAssistant(config, "");
        assistant.setCurrentNamespace(Tag.class.getName());
        TableInfoHelper.initTableInfo(assistant, Tag.class);
    }

    @BeforeEach
    void setup() {
        queryService    = new TaskQueryService(taskMapper, animeMapper, tagMapper);
        mutationService = new TaskMutationService(taskMapper, imageMapper, linkMapper,
                subTaskMapper, animeMapper, queryService, sseService, auditService);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        new AuthUser(USER_ID, "testuser", "user"), null, List.of()));
    }

    @AfterEach
    void cleanupSecurity() {
        SecurityContextHolder.clearContext();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Task task() {
        return Task.builder()
                .id(TASK_ID).userId(USER_ID)
                .text("测试任务").done(false)
                .taskDate(LocalDate.now())
                .iceCream(0).isSports(false)
                .images(List.of()).links(List.of())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private Anime anime() {
        return Anime.builder().id(10L).name("测试番剧").coverUrl("c1.jpg")
                .currentEp(5).totalEp(12).status("airing")
                .userId(USER_ID).deleted(0).build();
    }

    // ══════════════════════════════════════════════════════
    //  create
    // ══════════════════════════════════════════════════════

    @Test
    void create_withAllFields_returnsCreatedTask() {
        TaskDto.CreateRequest req = new TaskDto.CreateRequest();
        req.setText("新任务");
        req.setDone(false);
        req.setTaskDate(LocalDate.of(2026, 5, 10));
        req.setIsSports(true);
        req.setCalories(200);
        req.setDuration(45);
        req.setTagIds(List.of(1L, 2L));
        when(tagMapper.selectCount(any())).thenReturn(2L);

        doAnswer(inv -> {
            ((Task) inv.getArgument(0)).setId(10L);
            return 1;
        }).when(taskMapper).insert(any(Task.class));
        when(taskMapper.selectByIdWithAttachments(eq(10L), eq(USER_ID))).thenReturn(task());

        TaskDto.TaskResponse result = mutationService.create(USER_ID, req);

        assertThat(result.getText()).isEqualTo("测试任务");
        verify(tagMapper).insertTaskTags(eq(10L), eq(List.of(1L, 2L)));
        verify(sseService).push(eq(USER_ID), eq("task:created"), anyString());
        verify(auditService).log(eq(USER_ID), eq("testuser"), eq("TASK_CREATE"),
                eq("task"), eq(10L), eq("新任务"), any());
    }

    @Test
    void create_withForeignTag_throws() {
        TaskDto.CreateRequest req = new TaskDto.CreateRequest();
        req.setText("foreign tag");
        req.setTagIds(List.of(999L));
        when(tagMapper.selectCount(any())).thenReturn(0L);

        assertThatThrownBy(() -> mutationService.create(USER_ID, req))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Tag not found");
        verify(taskMapper, never()).insert(any(Task.class));
    }

    @Test
    void create_withForeignAnime_throws() {
        TaskDto.CreateRequest req = new TaskDto.CreateRequest();
        req.setText("foreign anime");
        req.setAnimeId(999L);
        when(animeMapper.selectCount(any())).thenReturn(0L);

        assertThatThrownBy(() -> mutationService.create(USER_ID, req))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Anime not found");
        verify(taskMapper, never()).insert(any(Task.class));
    }

    @Test
    void create_defaultDateUsesToday() {
        TaskDto.CreateRequest req = new TaskDto.CreateRequest();
        req.setText("今日任务");

        doAnswer(inv -> {
            ((Task) inv.getArgument(0)).setId(11L);
            return 1;
        }).when(taskMapper).insert(any(Task.class));
        when(taskMapper.selectByIdWithAttachments(eq(11L), eq(USER_ID))).thenReturn(task());

        mutationService.create(USER_ID, req);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskMapper).insert(captor.capture());
        assertThat(captor.getValue().getTaskDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void create_sportsTask_calculatesIceCream() {
        TaskDto.CreateRequest req = new TaskDto.CreateRequest();
        req.setText("跑步");
        req.setDuration(90);

        doAnswer(inv -> {
            ((Task) inv.getArgument(0)).setId(12L);
            return 1;
        }).when(taskMapper).insert(any(Task.class));
        when(taskMapper.selectByIdWithAttachments(eq(12L), eq(USER_ID))).thenReturn(task());

        mutationService.create(USER_ID, req);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskMapper).insert(captor.capture());
        assertThat(captor.getValue().getIceCream()).isEqualTo(2); // 90/45 = 2
    }

    @Test
    void create_withReminderFields_persistsReminder() {
        LocalDateTime remindAt = LocalDateTime.of(2026, 5, 14, 9, 30);
        TaskDto.CreateRequest req = new TaskDto.CreateRequest();
        req.setText("remind me");
        req.setReminderEnabled(true);
        req.setRemindAt(remindAt);

        doAnswer(inv -> {
            ((Task) inv.getArgument(0)).setId(13L);
            return 1;
        }).when(taskMapper).insert(any(Task.class));
        when(taskMapper.selectByIdWithAttachments(eq(13L), eq(USER_ID))).thenReturn(
                Task.builder()
                        .id(13L).userId(USER_ID).text("remind me").done(false)
                        .taskDate(LocalDate.now()).reminderEnabled(true).remindAt(remindAt)
                        .images(List.of()).links(List.of())
                        .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                        .build());

        TaskDto.TaskResponse result = mutationService.create(USER_ID, req);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskMapper).insert(captor.capture());
        assertThat(captor.getValue().getReminderEnabled()).isTrue();
        assertThat(captor.getValue().getRemindAt()).isEqualTo(remindAt);
        assertThat(captor.getValue().getRemindedAt()).isNull();
        assertThat(result.getReminderEnabled()).isTrue();
        assertThat(result.getRemindAt()).isEqualTo(remindAt);
    }

    // ══════════════════════════════════════════════════════
    //  update
    // ══════════════════════════════════════════════════════

    @Test
    void update_partialFields_updatesOnlyProvided() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        TaskDto.UpdateRequest req = new TaskDto.UpdateRequest();
        req.setText("新文本");

        TaskDto.TaskResponse result = mutationService.update(USER_ID, TASK_ID, req);

        assertThat(result).isNotNull();
        verify(taskMapper).update(isNull(), any(LambdaUpdateWrapper.class));
        verify(sseService).push(eq(USER_ID), eq("task:updated"), anyString());
    }

    @Test
    void update_notFound_throws() {
        when(taskMapper.selectByIdWithAttachments(anyLong(), anyLong())).thenReturn(null);

        TaskDto.UpdateRequest req = new TaskDto.UpdateRequest();
        req.setText("新文本");

        assertThatThrownBy(() -> mutationService.update(USER_ID, 999L, req))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_withTags_replacesTags() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        TaskDto.UpdateRequest req = new TaskDto.UpdateRequest();
        req.setTagIds(List.of(10L));
        when(tagMapper.selectCount(any())).thenReturn(1L);

        mutationService.update(USER_ID, TASK_ID, req);

        verify(tagMapper).deleteTaskTagsByTask(TASK_ID);
        verify(tagMapper).insertTaskTags(eq(TASK_ID), eq(List.of(10L)));
    }

    @Test
    void update_withEmptyTags_clearsTags() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        TaskDto.UpdateRequest req = new TaskDto.UpdateRequest();
        req.setTagIds(List.of());

        mutationService.update(USER_ID, TASK_ID, req);

        verify(tagMapper).deleteTaskTagsByTask(TASK_ID);
        verify(tagMapper, never()).insertTaskTags(anyLong(), anyList());
    }

    // ══════════════════════════════════════════════════════
    //  toggle
    // ══════════════════════════════════════════════════════

    @Test
    void toggle_notDone_becomesDone() {
        Task pre = task();
        Task post = task();
        post.setDone(true);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID))
                .thenReturn(pre)   // findOwned() at top
                .thenReturn(post); // findOwned() for response build
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        TaskDto.TaskResponse result = mutationService.toggle(USER_ID, TASK_ID);

        assertThat(result.getDone()).isTrue();
        verify(taskMapper, times(2)).selectByIdWithAttachments(TASK_ID, USER_ID);
        verify(sseService).push(eq(USER_ID), eq("task:updated"), anyString());
    }

    @Test
    void toggle_done_becomesNotDone() {
        Task pre = task();
        pre.setDone(true);
        Task post = task();
        post.setDone(false);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID))
                .thenReturn(pre)
                .thenReturn(post);
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        TaskDto.TaskResponse result = mutationService.toggle(USER_ID, TASK_ID);

        assertThat(result.getDone()).isFalse();
    }

    // ══════════════════════════════════════════════════════
    //  delete
    // ══════════════════════════════════════════════════════

    @Test
    void delete_existingTask_softDeletes() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        mutationService.delete(USER_ID, TASK_ID);

        verify(taskMapper).update(isNull(), any(LambdaUpdateWrapper.class));
        verify(subTaskMapper, never()).delete(any());
        verify(imageMapper, never()).delete(any());
        verify(linkMapper, never()).delete(any());
        verify(tagMapper, never()).deleteTaskTagsByTask(TASK_ID);
        verify(sseService).push(eq(USER_ID), eq("task:deleted"), anyString());
        verify(auditService).log(eq(USER_ID), eq("testuser"), eq("TASK_DELETE"),
                eq("task"), eq(TASK_ID), isNull(), any());
    }

    @Test
    void delete_notFound_throws() {
        when(taskMapper.selectByIdWithAttachments(anyLong(), anyLong())).thenReturn(null);

        assertThatThrownBy(() -> mutationService.delete(USER_ID, 999L))
                .isInstanceOf(NotFoundException.class);
    }

    // ══════════════════════════════════════════════════════
    //  clearCompleted
    // ══════════════════════════════════════════════════════

    @Test
    void clearCompleted_returnsDeletedCount() {
        Task t1 = task();
        Task t2 = task();
        t2.setId(2L);
        when(taskMapper.selectList(any())).thenReturn(List.of(t1, t2));
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(5);

        int count = mutationService.clearCompleted(USER_ID);

        assertThat(count).isEqualTo(5);
        verify(subTaskMapper, never()).delete(any());
        verify(imageMapper, never()).delete(any());
        verify(linkMapper, never()).delete(any());
        verify(tagMapper, never()).deleteTaskTagsByTask(anyLong());
    }

    @Test
    void clearCompleted_noneCompleted_returnsZero() {
        when(taskMapper.selectList(any())).thenReturn(List.of());

        int count = mutationService.clearCompleted(USER_ID);

        assertThat(count).isZero();
        verify(taskMapper, never()).update(any(), any());
    }

    @Test
    void purgeTrash_hardDeletesDependents() {
        when(taskMapper.selectTrashIdsByUser(USER_ID)).thenReturn(List.of(TASK_ID, 2L));
        when(taskMapper.hardDeleteByIds(List.of(TASK_ID, 2L))).thenReturn(2);

        int count = mutationService.purgeTrash(USER_ID);

        assertThat(count).isEqualTo(2);
        verify(subTaskMapper).delete(any());
        verify(imageMapper).delete(any());
        verify(linkMapper).delete(any());
        verify(tagMapper).deleteTaskTagsByTask(TASK_ID);
        verify(tagMapper).deleteTaskTagsByTask(2L);
        verify(taskMapper).hardDeleteByIds(List.of(TASK_ID, 2L));
    }

    // ══════════════════════════════════════════════════════
    //  restore
    // ══════════════════════════════════════════════════════

    @Test
    void restore_deletedTask_restoresSuccessfully() {
        Task deletedTask = task();
        deletedTask.setDeleted(1);
        when(taskMapper.selectByIdIgnoreLogic(TASK_ID)).thenReturn(deletedTask);
        when(taskMapper.restoreById(TASK_ID, USER_ID)).thenReturn(1);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());

        TaskDto.TaskResponse result = mutationService.restore(USER_ID, TASK_ID);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(TASK_ID);
    }

    @Test
    void restore_notFound_throws() {
        when(taskMapper.selectByIdIgnoreLogic(anyLong())).thenReturn(null);

        assertThatThrownBy(() -> mutationService.restore(USER_ID, 999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void restore_wrongUser_throws() {
        Task otherTask = task();
        otherTask.setUserId(999L);
        when(taskMapper.selectByIdIgnoreLogic(TASK_ID)).thenReturn(otherTask);

        assertThatThrownBy(() -> mutationService.restore(USER_ID, TASK_ID))
                .isInstanceOf(NotFoundException.class);
    }

    // ══════════════════════════════════════════════════════
    //  copyToDate
    // ══════════════════════════════════════════════════════

    @Test
    void copyToDate_createsCopyWithCorrectFields() {
        LocalDate target = LocalDate.of(2026, 5, 20);
        Task source = task();
        source.setTaskDate(LocalDate.of(2026, 5, 1));
        source.setAnimeId(10L);
        source.setIsSports(true);
        source.setCalories(200);
        source.setDuration(90);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(source);
        doAnswer(inv -> {
            ((Task) inv.getArgument(0)).setId(99L);
            return 1;
        }).when(taskMapper).insert(any(Task.class));
        when(taskMapper.selectByIdWithAttachments(eq(99L), eq(USER_ID))).thenReturn(task());
        when(tagMapper.selectTagIdsByTask(TASK_ID)).thenReturn(List.of(1L, 2L));

        TaskDto.TaskResponse result = mutationService.copyToDate(USER_ID, TASK_ID, target);

        assertThat(result).isNotNull();
        verify(taskMapper).insert(argThat((Task t) ->
                t.getTaskDate().equals(target) &&
                t.getText().equals("测试任务") &&
                !t.getDone() &&
                t.getAnimeId() == 10L
        ));
        verify(tagMapper).insertTaskTags(eq(99L), eq(List.of(1L, 2L)));
    }

    @Test
    void copyToDate_nullTarget_usesToday() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        doAnswer(inv -> {
            ((Task) inv.getArgument(0)).setId(100L);
            return 1;
        }).when(taskMapper).insert(any(Task.class));
        when(taskMapper.selectByIdWithAttachments(eq(100L), eq(USER_ID))).thenReturn(task());
        when(tagMapper.selectTagIdsByTask(TASK_ID)).thenReturn(List.of());

        mutationService.copyToDate(USER_ID, TASK_ID, null);

        verify(taskMapper).insert(argThat((Task t) -> t.getTaskDate().equals(LocalDate.now())));
    }

    // ══════════════════════════════════════════════════════
    //  bulkAction
    // ══════════════════════════════════════════════════════

    @Test
    void bulkAction_complete_updatesAll() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L, 2L));
        req.setAction("complete");
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(2);

        int result = mutationService.bulkAction(USER_ID, req);

        assertThat(result).isEqualTo(2);
    }

    @Test
    void bulkAction_changeDate_updatesDate() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("change-date");
        req.setNewDate(LocalDate.of(2026, 5, 15));
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        int result = mutationService.bulkAction(USER_ID, req);

        assertThat(result).isEqualTo(1);
    }

    @Test
    void bulkAction_changeDateWithoutDate_throws() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("change-date");

        assertThatThrownBy(() -> mutationService.bulkAction(USER_ID, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("需要传 newDate");
    }

    @Test
    void bulkAction_addTag_addsIfNotExists() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("add-tag");
        req.setTagId(5L);

        when(tagMapper.selectCount(any())).thenReturn(1L);
        when(taskMapper.selectById(1L)).thenReturn(task());
        when(tagMapper.selectTagIdsByTask(1L)).thenReturn(List.of(1L));
        when(tagMapper.insertTaskTags(1L, List.of(5L))).thenReturn(1);

        int result = mutationService.bulkAction(USER_ID, req);

        assertThat(result).isEqualTo(1);
        verify(tagMapper).insertTaskTags(1L, List.of(5L));
    }

    @Test
    void bulkAction_addTag_skipsIfAlreadyExists() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("add-tag");
        req.setTagId(5L);

        when(tagMapper.selectCount(any())).thenReturn(1L);
        when(taskMapper.selectById(1L)).thenReturn(task());
        when(tagMapper.selectTagIdsByTask(1L)).thenReturn(List.of(5L));

        int result = mutationService.bulkAction(USER_ID, req);

        assertThat(result).isZero();
        verify(tagMapper, never()).insertTaskTags(anyLong(), anyList());
    }

    @Test
    void bulkAction_addTagWithoutTagId_throws() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("add-tag");

        assertThatThrownBy(() -> mutationService.bulkAction(USER_ID, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("需要传 tagId");
    }

    @Test
    void bulkAction_removeTag_skipsForeignTasks() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L, 2L));
        req.setAction("remove-tag");
        req.setTagId(5L);

        when(tagMapper.selectCount(any())).thenReturn(1L);
        when(taskMapper.selectById(1L)).thenReturn(task());
        Task secondTask = task();
        secondTask.setId(2L);
        secondTask.setUserId(999L);
        when(taskMapper.selectById(2L)).thenReturn(secondTask);
        when(tagMapper.deleteTaskTagPair(1L, 5L)).thenReturn(1);

        int result = mutationService.bulkAction(USER_ID, req);

        assertThat(result).isEqualTo(1);
        verify(tagMapper).deleteTaskTagPair(1L, 5L);
        verify(tagMapper, never()).deleteTaskTagPair(2L, 5L);
    }

    @Test
    void bulkAction_invalidAction_throws() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("invalid");

        assertThatThrownBy(() -> mutationService.bulkAction(USER_ID, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不支持的批量动作");
    }

    @Test
    void bulkAction_emptyTaskIds_returnsZero() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of());
        req.setAction("complete");

        int result = mutationService.bulkAction(USER_ID, req);

        assertThat(result).isZero();
        verify(taskMapper, never()).update(any(), any());
    }

    // ══════════════════════════════════════════════════════
    //  updateLinkedAnime
    // ══════════════════════════════════════════════════════

    @Test
    void updateLinkedAnime_validRequest_updatesAnime() {
        Task taskWithAnime = task();
        taskWithAnime.setAnimeId(10L);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(taskWithAnime);
        when(animeMapper.selectById(10L)).thenReturn(anime());

        TaskDto.LinkedAnimeUpdateRequest req = new TaskDto.LinkedAnimeUpdateRequest();
        req.setCurrentEp(6);
        req.setSiteUrl("https://example.com/ep6");

        mutationService.updateLinkedAnime(USER_ID, TASK_ID, req);

        verify(animeMapper).update(isNull(), any(LambdaUpdateWrapper.class));
    }

    @Test
    void updateLinkedAnime_noAnimeLinked_throws() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());

        TaskDto.LinkedAnimeUpdateRequest req = new TaskDto.LinkedAnimeUpdateRequest();
        req.setCurrentEp(1);

        assertThatThrownBy(() -> mutationService.updateLinkedAnime(USER_ID, TASK_ID, req))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("未关联番剧");
    }

    @Test
    void updateLinkedAnime_epExceedsTotal_throws() {
        Task taskWithAnime = task();
        taskWithAnime.setAnimeId(10L);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(taskWithAnime);
        when(animeMapper.selectById(10L)).thenReturn(anime());

        TaskDto.LinkedAnimeUpdateRequest req = new TaskDto.LinkedAnimeUpdateRequest();
        req.setCurrentEp(20);

        assertThatThrownBy(() -> mutationService.updateLinkedAnime(USER_ID, TASK_ID, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("进度不能超过总集数");
    }

    // ══════════════════════════════════════════════════════
    //  pushBulkSync
    // ══════════════════════════════════════════════════════

    @Test
    void pushBulkSync_delegatesToSseService() {
        mutationService.pushBulkSync(USER_ID, "complete");

        verify(sseService).push(USER_ID, "task:bulk", "{\"action\":\"complete\"}");
    }
}
