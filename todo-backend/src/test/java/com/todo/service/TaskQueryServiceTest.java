package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.todo.dto.TaskDto;
import com.todo.entity.Anime;
import com.todo.entity.Tag;
import com.todo.entity.Task;
import com.todo.exception.NotFoundException;
import com.todo.mapper.AnimeMapper;
import com.todo.mapper.TagMapper;
import com.todo.mapper.TaskMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskQueryServiceTest {

    @Mock TaskMapper  taskMapper;
    @Mock AnimeMapper animeMapper;
    @Mock TagMapper   tagMapper;
    @InjectMocks TaskQueryService queryService;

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

    // ── list ──────────────────────────────────────────────────────────

    @Test
    void list_withFilterActive_returnsActiveTasks() {
        doAnswer(inv -> {
            Page<Task> p = inv.getArgument(0);
            p.setRecords(List.of(task()));
            p.setTotal(1);
            return null;
        }).when(taskMapper).selectPageWithAttachments(any(), eq(USER_ID), eq("0"),
                isNull(), isNull(), isNull(), isNull());

        TaskDto.PageResult result = queryService.list(USER_ID, "active",
                null, null, null, null, 0, 50);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).getText()).isEqualTo("测试任务");
    }

    @Test
    void list_withDateRange_returnsFilteredTasks() {
        LocalDate start = LocalDate.of(2026, 5, 1);
        LocalDate end   = LocalDate.of(2026, 5, 10);
        doAnswer(inv -> {
            Page<Task> p = inv.getArgument(0);
            p.setRecords(List.of(task()));
            p.setTotal(1);
            return null;
        }).when(taskMapper).selectPageWithAttachments(any(), eq(USER_ID), isNull(),
                eq(start), eq(end), isNull(), isNull());

        TaskDto.PageResult result = queryService.list(USER_ID, "all", start, end,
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

        TaskDto.PageResult result = queryService.list(USER_ID, "all",
                null, null, null, null, 0, 50);

        assertThat(result.getItems()).isEmpty();
        assertThat(result.getTotal()).isZero();
    }

    // ── get ───────────────────────────────────────────────────────────

    @Test
    void list_withForeignTag_throws() {
        when(tagMapper.selectCount(any())).thenReturn(0L);

        assertThatThrownBy(() -> queryService.list(USER_ID, "all",
                null, null, null, 999L, 0, 50))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Tag not found");
    }

    @Test
    void get_existingTask_returnsTask() {
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task());

        TaskDto.TaskResponse result = queryService.get(USER_ID, TASK_ID);

        assertThat(result.getId()).isEqualTo(TASK_ID);
        assertThat(result.getText()).isEqualTo("测试任务");
    }

    @Test
    void get_withForeignAnimeId_doesNotExposeAnime() {
        Task task = task();
        task.setAnimeId(999L);
        when(taskMapper.selectByIdWithAttachments(TASK_ID, USER_ID)).thenReturn(task);
        when(animeMapper.selectOne(any())).thenReturn(null);

        TaskDto.TaskResponse result = queryService.get(USER_ID, TASK_ID);

        assertThat(result.getAnime()).isNull();
    }

    @Test
    void get_notFound_throws() {
        when(taskMapper.selectByIdWithAttachments(anyLong(), anyLong())).thenReturn(null);

        assertThatThrownBy(() -> queryService.get(USER_ID, 999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("任务不存在");
    }

    // ── listDates ─────────────────────────────────────────────────────

    @Test
    void listDates_returnsDates() {
        when(taskMapper.selectDistinctDates(USER_ID))
                .thenReturn(List.of(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 2)));

        List<LocalDate> dates = queryService.listDates(USER_ID);

        assertThat(dates).hasSize(2);
        assertThat(dates).contains(LocalDate.of(2026, 5, 1));
    }

    // ── dayStats / totalSportsStats / stats ───────────────────────────

    @Test
    void dayStats_specificDate_returnsStats() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        TaskDto.DayStats expected = new TaskDto.DayStats(date, 2, 500, 90, 3);
        when(taskMapper.selectDayStats(USER_ID, date)).thenReturn(expected);

        TaskDto.DayStats result = queryService.dayStats(USER_ID, date);

        assertThat(result.getTotalIceCream()).isEqualTo(2);
        assertThat(result.getTotalCalories()).isEqualTo(500);
    }

    @Test
    void dayStats_nullDate_usesToday() {
        TaskDto.DayStats stats = new TaskDto.DayStats(LocalDate.now(), 0, 0, 0, 0);
        when(taskMapper.selectDayStats(USER_ID, LocalDate.now())).thenReturn(stats);

        TaskDto.DayStats result = queryService.dayStats(USER_ID, null);

        assertThat(result.getDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void totalSportsStats_returnsAggregatedStats() {
        TaskDto.DayStats expected = new TaskDto.DayStats(null, 3, 1500, 180, 5);
        when(taskMapper.selectTotalSportsStats(USER_ID)).thenReturn(expected);

        TaskDto.DayStats result = queryService.totalSportsStats(USER_ID);

        assertThat(result.getTotalCalories()).isEqualTo(1500);
    }

    @Test
    void stats_countsActiveAndDone() {
        when(taskMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(5L)  // active
                .thenReturn(3L); // done

        TaskDto.TaskStats result = queryService.stats(USER_ID);

        assertThat(result.total()).isEqualTo(8);
        assertThat(result.active()).isEqualTo(5);
        assertThat(result.done()).isEqualTo(3);
    }

    // ── searchByFullText ──────────────────────────────────────────────

    @Test
    void searchByFullText_withResults_returnsSearchResult() {
        Task t = task();
        t.setRank(0.8);
        when(taskMapper.countByFullText(USER_ID, "测试")).thenReturn(1L);
        when(taskMapper.selectByFullText(USER_ID, "测试", 20, 0)).thenReturn(List.of(t));

        TaskDto.SearchResult result = queryService.searchByFullText(USER_ID, "测试", 0, 20);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getMaxRank()).isEqualTo(0.8);
        assertThat(result.getQuery()).isEqualTo("测试");
    }

    @Test
    void searchByFullText_emptyQuery_returnsEmpty() {
        TaskDto.SearchResult result = queryService.searchByFullText(USER_ID, "", 0, 20);

        assertThat(result.getTotal()).isZero();
        assertThat(result.getItems()).isEmpty();
        verify(taskMapper, never()).countByFullText(anyLong(), anyString());
    }

    @Test
    void searchByFullText_noResults_returnsEmpty() {
        when(taskMapper.countByFullText(USER_ID, "nothing")).thenReturn(0L);

        TaskDto.SearchResult result = queryService.searchByFullText(USER_ID, "nothing", 0, 20);

        assertThat(result.getTotal()).isZero();
        assertThat(result.getItems()).isEmpty();
    }
}
