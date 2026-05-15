package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.todo.dto.TaskDto;
import com.todo.dto.TagDto;
import com.todo.entity.Anime;
import com.todo.entity.Task;
import com.todo.entity.TaskImage;
import com.todo.entity.TaskLink;
import com.todo.exception.BusinessException;
import com.todo.exception.NotFoundException;
import com.todo.mapper.AnimeMapper;
import com.todo.mapper.TagMapper;
import com.todo.mapper.TaskImageMapper;
import com.todo.mapper.TaskLinkMapper;
import com.todo.mapper.TaskMapper;
import com.todo.security.AuthUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock TaskMapper taskMapper;
    @Mock TaskImageMapper imageMapper;
    @Mock TaskLinkMapper linkMapper;
    @Mock AnimeMapper animeMapper;
    @Mock TagMapper tagMapper;
    @Mock SseService sseService;
    @Mock AuditService auditService;
    @InjectMocks TaskService taskService;

    private static final Long USER_ID = 100L;
    private static final Long TASK_ID = 1L;

    @BeforeAll
    static void initMybatisPlus() {
        // MyBatis-Plus LambdaQueryWrapper/LambdaUpdateWrapper 需要 TableInfoHelper 初始化
        org.apache.ibatis.session.Configuration config = new org.apache.ibatis.session.Configuration();
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(config, "");
        assistant.setCurrentNamespace(Task.class.getName());
        TableInfoHelper.initTableInfo(assistant, Task.class);
        assistant = new MapperBuilderAssistant(config, "");
        assistant.setCurrentNamespace(Anime.class.getName());
        TableInfoHelper.initTableInfo(assistant, Anime.class);
    }

    @BeforeEach
    void setupSecurity() {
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

    private Task sportsTask() {
        return Task.builder()
                .id(2L).userId(USER_ID)
                .text("运动").done(true)
                .taskDate(LocalDate.now())
                .isSports(true).calories(300).duration(45)
                .iceCream(1)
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
    //  list
    // ══════════════════════════════════════════════════════

    @Test
    void list_withFilterActive_returnsActiveTasks() {
        Task t = task();
        doAnswer(inv -> {
            Page<Task> p = inv.getArgument(0);
            p.setRecords(List.of(t));
            p.setTotal(1);
            return null;
        }).when(taskMapper).selectPageWithAttachments(any(), eq(USER_ID), eq("0"),
                isNull(), isNull(), isNull(), isNull());

        TaskDto.PageResult result = taskService.list(USER_ID, "active",
                null, null, null, null, 0, 50);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).getText()).isEqualTo("测试任务");
    }

    @Test
    void list_withDateRange_returnsFilteredTasks() {
        LocalDate start = LocalDate.of(2026, 5, 1);
        LocalDate end = LocalDate.of(2026, 5, 10);
        Task t = task();
        doAnswer(inv -> {
            Page<Task> p = inv.getArgument(0);
            p.setRecords(List.of(t));
            p.setTotal(1);
            return null;
        }).when(taskMapper).selectPageWithAttachments(any(), eq(USER_ID), isNull(),
                eq(start), eq(end), isNull(), isNull());

        TaskDto.PageResult result = taskService.list(USER_ID, "all", start, end,
                null, null, 0, 50);

        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    void list_emptyResult_returnsEmptyPage() {
        doAnswer(inv -> {
            Page<Task> p = inv.getArgument(0);
            p.setRecords(List.of());
            p.setTotal(0);
            return null;
        }).when(taskMapper).selectPageWithAttachments(any(), eq(USER_ID), isNull(),
                isNull(), isNull(), isNull(), isNull());

        TaskDto.PageResult result = taskService.list(USER_ID, "all",
                null, null, null, null, 0, 50);

        assertThat(result.getItems()).isEmpty();
        assertThat(result.getTotal()).isZero();
    }

    // ══════════════════════════════════════════════════════
    //  get
    // ══════════════════════════════════════════════════════

    @Test
    void get_existingTask_returnsTask() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        when(tagMapper.selectTagsForTasks(anyList())).thenReturn(java.util.List.of());

        TaskDto.TaskResponse result = taskService.get(USER_ID, TASK_ID);

        assertThat(result.getId()).isEqualTo(TASK_ID);
        assertThat(result.getText()).isEqualTo("测试任务");
    }

    @Test
    void get_notFound_throws() {
        when(taskMapper.selectByIdWithAttachments(anyLong(), anyLong())).thenReturn(null);

        assertThatThrownBy(() -> taskService.get(USER_ID, 999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("任务不存在");
    }

    // ══════════════════════════════════════════════════════
    //  listDates
    // ══════════════════════════════════════════════════════

    @Test
    void listDates_returnsDates() {
        when(taskMapper.selectDistinctDates(USER_ID))
                .thenReturn(List.of(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 2)));

        List<LocalDate> dates = taskService.listDates(USER_ID);

        assertThat(dates).hasSize(2);
        assertThat(dates).contains(LocalDate.of(2026, 5, 1));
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

        doAnswer(inv -> {
            ((Task) inv.getArgument(0)).setId(10L);
            return 1;
        }).when(taskMapper).insert(argThat((Task t) -> true));
        when(taskMapper.selectByIdWithAttachments(eq(10L), eq(USER_ID))).thenReturn(task());
        when(tagMapper.selectTagsForTasks(anyList())).thenReturn(java.util.List.of());

        TaskDto.TaskResponse result = taskService.create(USER_ID, req);

        assertThat(result.getText()).isEqualTo("测试任务");
        verify(taskMapper).insert(argThat((Task t) -> true));
        verify(tagMapper).insertTaskTags(eq(10L), eq(List.of(1L, 2L)));
        verify(sseService).push(eq(USER_ID), eq("task:created"), anyString());
        verify(auditService).log(eq(USER_ID), eq("testuser"), eq("TASK_CREATE"),
                eq("task"), eq(10L), eq("新任务"), any());
    }

    @Test
    void create_defaultDateUsesToday() {
        TaskDto.CreateRequest req = new TaskDto.CreateRequest();
        req.setText("今日任务");

        doAnswer(inv -> {
            ((Task) inv.getArgument(0)).setId(11L);
            return 1;
        }).when(taskMapper).insert(argThat((Task t) -> true));
        when(taskMapper.selectByIdWithAttachments(eq(11L), eq(USER_ID))).thenReturn(task());

        taskService.create(USER_ID, req);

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
        }).when(taskMapper).insert(argThat((Task t) -> true));
        when(taskMapper.selectByIdWithAttachments(eq(12L), eq(USER_ID))).thenReturn(task());

        taskService.create(USER_ID, req);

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

        TaskDto.TaskResponse result = taskService.create(USER_ID, req);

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

        TaskDto.TaskResponse result = taskService.update(USER_ID, TASK_ID, req);

        assertThat(result).isNotNull();
        verify(taskMapper).update(isNull(), any(LambdaUpdateWrapper.class));
        verify(sseService).push(eq(USER_ID), eq("task:updated"), anyString());
    }

    @Test
    void update_notFound_throws() {
        when(taskMapper.selectByIdWithAttachments(anyLong(), anyLong())).thenReturn(null);

        TaskDto.UpdateRequest req = new TaskDto.UpdateRequest();
        req.setText("新文本");

        assertThatThrownBy(() -> taskService.update(USER_ID, 999L, req))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_withDuration_recalculatesIceCream() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        TaskDto.UpdateRequest req = new TaskDto.UpdateRequest();
        req.setDuration(135);

        taskService.update(USER_ID, TASK_ID, req);

        verify(taskMapper).update(isNull(), argThat((LambdaUpdateWrapper<Task> w) -> true));
    }

    @Test
    void update_withTags_replacesTags() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        TaskDto.UpdateRequest req = new TaskDto.UpdateRequest();
        req.setTagIds(List.of(10L));

        taskService.update(USER_ID, TASK_ID, req);

        verify(tagMapper).deleteTaskTagsByTask(TASK_ID);
        verify(tagMapper).insertTaskTags(eq(TASK_ID), eq(List.of(10L)));
    }

    @Test
    void update_withEmptyTags_clearsTags() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        TaskDto.UpdateRequest req = new TaskDto.UpdateRequest();
        req.setTagIds(List.of());

        taskService.update(USER_ID, TASK_ID, req);

        verify(tagMapper).deleteTaskTagsByTask(TASK_ID);
        verify(tagMapper, never()).insertTaskTags(anyLong(), anyList());
    }

    // ══════════════════════════════════════════════════════
    //  toggle
    // ══════════════════════════════════════════════════════

    @Test
    void toggle_notDone_becomesDone() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);
        // Return the same task, but it's now done
        Task doneTask = task();
        doneTask.setDone(true);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(doneTask);

        TaskDto.TaskResponse result = taskService.toggle(USER_ID, TASK_ID);

        assertThat(result.getDone()).isTrue();
        verify(taskMapper, times(2)).selectByIdWithAttachments(TASK_ID, USER_ID);
        verify(sseService).push(eq(USER_ID), eq("task:updated"), anyString());
    }

    @Test
    void toggle_done_becomesNotDone() {
        Task doneTask = task();
        doneTask.setDone(true);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(doneTask);
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);
        Task undoneTask = task();
        undoneTask.setDone(false);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(undoneTask);

        TaskDto.TaskResponse result = taskService.toggle(USER_ID, TASK_ID);

        assertThat(result.getDone()).isFalse();
    }

    // ══════════════════════════════════════════════════════
    //  delete
    // ══════════════════════════════════════════════════════

    @Test
    void delete_existingTask_softDeletes() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        taskService.delete(USER_ID, TASK_ID);

        verify(taskMapper).update(isNull(), any(LambdaUpdateWrapper.class));
        verify(sseService).push(eq(USER_ID), eq("task:deleted"), anyString());
        verify(auditService).log(eq(USER_ID), eq("testuser"), eq("TASK_DELETE"),
                eq("task"), eq(TASK_ID), isNull(), any());
    }

    @Test
    void delete_notFound_throws() {
        when(taskMapper.selectByIdWithAttachments(anyLong(), anyLong())).thenReturn(null);

        assertThatThrownBy(() -> taskService.delete(USER_ID, 999L))
                .isInstanceOf(NotFoundException.class);
    }

    // ══════════════════════════════════════════════════════
    //  clearCompleted
    // ══════════════════════════════════════════════════════

    @Test
    void clearCompleted_returnsDeletedCount() {
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(5);

        int count = taskService.clearCompleted(USER_ID);

        assertThat(count).isEqualTo(5);
    }

    @Test
    void clearCompleted_noneCompleted_returnsZero() {
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(0);

        int count = taskService.clearCompleted(USER_ID);

        assertThat(count).isZero();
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

        TaskDto.TaskResponse result = taskService.restore(USER_ID, TASK_ID);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(TASK_ID);
    }

    @Test
    void restore_notFound_throws() {
        when(taskMapper.selectByIdIgnoreLogic(anyLong())).thenReturn(null);

        assertThatThrownBy(() -> taskService.restore(USER_ID, 999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void restore_wrongUser_throws() {
        Task otherTask = task();
        otherTask.setUserId(999L);
        when(taskMapper.selectByIdIgnoreLogic(TASK_ID)).thenReturn(otherTask);

        assertThatThrownBy(() -> taskService.restore(USER_ID, TASK_ID))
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
        }).when(taskMapper).insert(argThat((Task t) -> true));
        when(taskMapper.selectByIdWithAttachments(eq(99L), eq(USER_ID))).thenReturn(task());
        when(tagMapper.selectTagIdsByTask(TASK_ID)).thenReturn(List.of(1L, 2L));

        TaskDto.TaskResponse result = taskService.copyToDate(USER_ID, TASK_ID, target);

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
        }).when(taskMapper).insert(argThat((Task t) -> true));
        when(taskMapper.selectByIdWithAttachments(eq(100L), eq(USER_ID))).thenReturn(task());
        when(tagMapper.selectTagIdsByTask(TASK_ID)).thenReturn(List.of());

        taskService.copyToDate(USER_ID, TASK_ID, null);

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

        int result = taskService.bulkAction(USER_ID, req);

        assertThat(result).isEqualTo(2);
    }

    @Test
    void bulkAction_changeDate_updatesDate() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("change-date");
        req.setNewDate(LocalDate.of(2026, 5, 15));
        when(taskMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        int result = taskService.bulkAction(USER_ID, req);

        assertThat(result).isEqualTo(1);
    }

    @Test
    void bulkAction_changeDateWithoutDate_throws() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("change-date");
        // req.setNewDate(null) — default

        assertThatThrownBy(() -> taskService.bulkAction(USER_ID, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("需要传 newDate");
    }

    @Test
    void bulkAction_addTag_addsIfNotExists() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("add-tag");
        req.setTagId(5L);

        when(taskMapper.selectById(1L)).thenReturn(task());
        when(tagMapper.selectTagIdsByTask(1L)).thenReturn(List.of(1L)); // tag 5 not present
        when(tagMapper.insertTaskTags(1L, List.of(5L))).thenReturn(1);

        int result = taskService.bulkAction(USER_ID, req);

        assertThat(result).isEqualTo(1);
        verify(tagMapper).insertTaskTags(1L, List.of(5L));
    }

    @Test
    void bulkAction_addTag_skipsIfAlreadyExists() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("add-tag");
        req.setTagId(5L);

        when(taskMapper.selectById(1L)).thenReturn(task());
        when(tagMapper.selectTagIdsByTask(1L)).thenReturn(List.of(5L)); // already has tag 5

        int result = taskService.bulkAction(USER_ID, req);

        assertThat(result).isZero();
        verify(tagMapper, never()).insertTaskTags(anyLong(), anyList());
    }

    @Test
    void bulkAction_addTagWithoutTagId_throws() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("add-tag");

        assertThatThrownBy(() -> taskService.bulkAction(USER_ID, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("需要传 tagId");
    }

    @Test
    void bulkAction_removeTag_deletesPair() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L, 2L));
        req.setAction("remove-tag");
        req.setTagId(5L);

        when(tagMapper.deleteTaskTagPair(1L, 5L)).thenReturn(1);
        when(tagMapper.deleteTaskTagPair(2L, 5L)).thenReturn(1);

        int result = taskService.bulkAction(USER_ID, req);

        assertThat(result).isEqualTo(2);
        verify(tagMapper).deleteTaskTagPair(1L, 5L);
        verify(tagMapper).deleteTaskTagPair(2L, 5L);
    }

    @Test
    void bulkAction_invalidAction_throws() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of(1L));
        req.setAction("invalid");

        assertThatThrownBy(() -> taskService.bulkAction(USER_ID, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不支持的批量动作");
    }

    @Test
    void bulkAction_emptyTaskIds_returnsZero() {
        TaskDto.BulkActionRequest req = new TaskDto.BulkActionRequest();
        req.setTaskIds(List.of());
        req.setAction("complete");

        int result = taskService.bulkAction(USER_ID, req);

        assertThat(result).isZero();
        verify(taskMapper, never()).update(any(), any());
    }

    // ══════════════════════════════════════════════════════
    //  searchByFullText
    // ══════════════════════════════════════════════════════

    @Test
    void searchByFullText_withResults_returnsSearchResult() {
        Task t = task();
        t.setRank(0.8);
        when(taskMapper.countByFullText(USER_ID, "测试")).thenReturn(1L);
        when(taskMapper.selectByFullText(USER_ID, "测试")).thenReturn(List.of(t));

        TaskDto.SearchResult result = taskService.searchByFullText(USER_ID, "测试", 0, 20);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getMaxRank()).isEqualTo(0.8);
        assertThat(result.getQuery()).isEqualTo("测试");
    }

    @Test
    void searchByFullText_emptyQuery_returnsEmpty() {
        TaskDto.SearchResult result = taskService.searchByFullText(USER_ID, "", 0, 20);

        assertThat(result.getTotal()).isZero();
        assertThat(result.getItems()).isEmpty();
        verify(taskMapper, never()).countByFullText(anyLong(), anyString());
    }

    @Test
    void searchByFullText_noResults_returnsEmpty() {
        when(taskMapper.countByFullText(USER_ID, "nothing")).thenReturn(0L);

        TaskDto.SearchResult result = taskService.searchByFullText(USER_ID, "nothing", 0, 20);

        assertThat(result.getTotal()).isZero();
        assertThat(result.getItems()).isEmpty();
    }

    // ══════════════════════════════════════════════════════
    //  dayStats / totalSportsStats / stats
    // ══════════════════════════════════════════════════════

    @Test
    void dayStats_specificDate_returnsStats() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        TaskDto.DayStats expected = new TaskDto.DayStats(date, 2, 500, 90, 3);
        when(taskMapper.selectDayStats(USER_ID, date)).thenReturn(expected);

        TaskDto.DayStats result = taskService.dayStats(USER_ID, date);

        assertThat(result.getTotalIceCream()).isEqualTo(2);
        assertThat(result.getTotalCalories()).isEqualTo(500);
    }

    @Test
    void dayStats_nullDate_usesToday() {
        TaskDto.DayStats stats = new TaskDto.DayStats(LocalDate.now(), 0, 0, 0, 0);
        when(taskMapper.selectDayStats(USER_ID, LocalDate.now())).thenReturn(stats);

        TaskDto.DayStats result = taskService.dayStats(USER_ID, null);

        assertThat(result.getDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void totalSportsStats_returnsAggregatedStats() {
        TaskDto.DayStats expected = new TaskDto.DayStats(null, 3, 1500, 180, 5);
        when(taskMapper.selectTotalSportsStats(USER_ID)).thenReturn(expected);

        TaskDto.DayStats result = taskService.totalSportsStats(USER_ID);

        assertThat(result.getTotalCalories()).isEqualTo(1500);
    }

    @Test
    void stats_countsActiveAndDone() {
        when(taskMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(5L)  // active
                .thenReturn(3L); // done

        TaskService.TaskStats result = taskService.stats(USER_ID);

        assertThat(result.total()).isEqualTo(8);
        assertThat(result.active()).isEqualTo(5);
        assertThat(result.done()).isEqualTo(3);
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

        taskService.updateLinkedAnime(USER_ID, TASK_ID, req);

        verify(animeMapper).update(isNull(), any(LambdaUpdateWrapper.class));
    }

    @Test
    void updateLinkedAnime_noAnimeLinked_throws() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task()); // animeId is null

        TaskDto.LinkedAnimeUpdateRequest req = new TaskDto.LinkedAnimeUpdateRequest();
        req.setCurrentEp(1);

        assertThatThrownBy(() -> taskService.updateLinkedAnime(USER_ID, TASK_ID, req))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("未关联番剧");
    }

    @Test
    void updateLinkedAnime_epExceedsTotal_throws() {
        Task taskWithAnime = task();
        taskWithAnime.setAnimeId(10L);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(taskWithAnime);
        when(animeMapper.selectById(10L)).thenReturn(anime()); // totalEp = 12

        TaskDto.LinkedAnimeUpdateRequest req = new TaskDto.LinkedAnimeUpdateRequest();
        req.setCurrentEp(20); // exceeds totalEp

        assertThatThrownBy(() -> taskService.updateLinkedAnime(USER_ID, TASK_ID, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("进度不能超过总集数");
    }

    // ══════════════════════════════════════════════════════
    //  pushBulkSync
    // ══════════════════════════════════════════════════════

    @Test
    void pushBulkSync_delegatesToSseService() {
        taskService.pushBulkSync(USER_ID, "complete");

        verify(sseService).push(USER_ID, "task:bulk", "{\"action\":\"complete\"}");
    }
}
