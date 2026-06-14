package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.todo.dto.TagDto;
import com.todo.dto.TaskDto;
import com.todo.entity.Anime;
import com.todo.entity.Tag;
import com.todo.entity.Task;
import com.todo.exception.NotFoundException;
import com.todo.mapper.AnimeMapper;
import com.todo.mapper.TagMapper;
import com.todo.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TaskQueryService {

    private final TaskMapper taskMapper;
    private final AnimeMapper animeMapper;
    final TagMapper tagMapper;   // package-private，供 TaskMutationService 共享

    public TaskDto.PageResult list(Long userId, String filter,
                                   LocalDate startDate, LocalDate endDate,
                                   String keyword, Long tagId,
                                   int page, int size) {
        validateOwnedTag(userId, tagId);
        String doneStr = "active".equalsIgnoreCase(filter) ? "0"
                       : "done".equalsIgnoreCase(filter)   ? "1"
                       : null;

        Page<Task> pageParam = new Page<>(page + 1, size);
        taskMapper.selectPageWithAttachments(pageParam, userId, doneStr, startDate, endDate, keyword, tagId);

        List<TaskDto.TaskResponse> items = pageParam.getRecords().stream()
                .map(t -> enrichAnime(userId, TaskDto.TaskResponse.from(t)))
                .toList();
        attachTags(items);

        return new TaskDto.PageResult(
                items,
                pageParam.getTotal(),
                (int) pageParam.getCurrent() - 1,
                (int) pageParam.getSize(),
                (int) pageParam.getPages()
        );
    }

    public TaskDto.TaskResponse get(Long userId, Long id) {
        TaskDto.TaskResponse resp = enrichAnime(userId, TaskDto.TaskResponse.from(findOwned(userId, id)));
        attachTags(List.of(resp));
        return resp;
    }

    public List<TaskDto.TaskResponse> trash(Long userId) {
        List<TaskDto.TaskResponse> items = taskMapper.selectTrashWithAttachments(userId).stream()
                .map(t -> enrichAnime(userId, TaskDto.TaskResponse.from(t)))
                .toList();
        attachTags(items);
        return items;
    }

    public List<LocalDate> listDates(Long userId) {
        return taskMapper.selectDistinctDates(userId);
    }

    public TaskDto.DayStats dayStats(Long userId, LocalDate date) {
        if (date == null) date = LocalDate.now();
        return taskMapper.selectDayStats(userId, date);
    }

    public TaskDto.DayStats totalSportsStats(Long userId) {
        return taskMapper.selectTotalSportsStats(userId);
    }

    public TaskDto.TaskStats stats(Long userId) {
        long active = taskMapper.selectCount(new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId).eq(Task::getDone, false).eq(Task::getDeleted, 0));
        long done = taskMapper.selectCount(new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId).eq(Task::getDone, true).eq(Task::getDeleted, 0));
        return new TaskDto.TaskStats(active + done, active, done);
    }

    public TaskDto.SearchResult searchByFullText(Long userId, String query, int page, int size) {
        if (query == null || query.isBlank()) {
            return new TaskDto.SearchResult(List.of(), 0, query != null ? query : "", 0.0);
        }
        long total = taskMapper.countByFullText(userId, query);
        if (total == 0) {
            return new TaskDto.SearchResult(List.of(), 0, query, 0.0);
        }

        int offset = page * size;
        List<Task> pageTasks = taskMapper.selectByFullText(userId, query, size, offset);
        double maxRank = pageTasks.stream()
                .mapToDouble(t -> t.getRank() != null ? t.getRank() : 0.0)
                .max().orElse(0.0);

        List<TaskDto.TaskResponse> items = pageTasks.stream()
                .distinct()
                .map(t -> enrichAnime(userId, TaskDto.TaskResponse.from(t)))
                .toList();
        attachTags(items);

        return TaskDto.SearchResult.builder()
                .items(items).total(total).query(query).maxRank(maxRank)
                .build();
    }

    // ── shared helpers（也供 TaskMutationService 使用）──────────────

    void attachTags(List<TaskDto.TaskResponse> tasks) {
        if (tasks == null || tasks.isEmpty()) return;
        List<Long> ids = tasks.stream().map(TaskDto.TaskResponse::getId).toList();
        List<TagDto.TaskTagRow> rows = tagMapper.selectTagsForTasks(ids);
        Map<Long, List<TagDto.TagResponse>> grouped = new HashMap<>();
        for (TagDto.TaskTagRow row : rows) {
            grouped.computeIfAbsent(row.getTaskId(), k -> new ArrayList<>())
                   .add(new TagDto.TagResponse(row.getTagId(), row.getTagName(), row.getTagColor()));
        }
        for (TaskDto.TaskResponse t : tasks) {
            t.setTags(grouped.getOrDefault(t.getId(), List.of()));
        }
    }

    TaskDto.TaskResponse enrichAnime(Long userId, TaskDto.TaskResponse resp) {
        if (resp.getAnimeId() == null) return resp;
        Anime anime = animeMapper.selectOne(new LambdaQueryWrapper<Anime>()
                .eq(Anime::getId, resp.getAnimeId())
                .eq(Anime::getUserId, userId)
                .eq(Anime::getDeleted, 0));
        if (anime != null && anime.getDeleted() == 0) {
            resp.setAnime(TaskDto.AnimeInfo.builder()
                    .id(anime.getId()).name(anime.getName())
                    .coverUrl(anime.getCoverUrl()).siteUrl(anime.getSiteUrl())
                    .currentEp(anime.getCurrentEp()).totalEp(anime.getTotalEp())
                    .status(anime.getStatus()).build());
        }
        return resp;
    }

    private void validateOwnedTag(Long userId, Long tagId) {
        if (tagId == null) return;
        long count = tagMapper.selectCount(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getId, tagId)
                .eq(Tag::getUserId, userId));
        if (count == 0) throw new NotFoundException("Tag not found");
    }

    Task findOwned(Long userId, Long id) {
        Task task = taskMapper.selectByIdWithAttachments(id, userId);
        if (task == null) throw new NotFoundException("任务不存在");
        return task;
    }
}
