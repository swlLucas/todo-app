package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.todo.dto.TaskDto;
import com.todo.entity.Task;
import com.todo.entity.TaskImage;
import com.todo.entity.TaskLink;
import com.todo.exception.NotFoundException;
import com.todo.entity.Anime;
import com.todo.mapper.AnimeMapper;
import com.todo.mapper.TaskImageMapper;
import com.todo.mapper.TaskLinkMapper;
import com.todo.mapper.TaskMapper;
import com.todo.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private static final int MINUTES_PER_ICECREAM = 45; // 45分钟 = 1个冰淇淋

    /** 根据运动时长换算冰淇淋数量 */
    private static Integer calcIceCream(Integer duration) {
        if (duration == null || duration <= 0) return 0;
        return (int) Math.ceil((double) duration / MINUTES_PER_ICECREAM);
    }

    private final TaskMapper      taskMapper;
    private final TaskImageMapper imageMapper;
    private final TaskLinkMapper  linkMapper;
    private final AnimeMapper     animeMapper;
    private final com.todo.mapper.TagMapper tagMapper;
    private final SseService      sseService;
    private final AuditService    auditService;

    // -------- 查询 --------

    public TaskDto.PageResult list(Long userId, String filter,
                                   LocalDate startDate, LocalDate endDate,
                                   String keyword, Long tagId,
                                   int page, int size) {
        String doneStr = "active".equalsIgnoreCase(filter) ? "0"
                       : "done".equalsIgnoreCase(filter)   ? "1"
                       : null;

        Page<Task> pageParam = new Page<>(page + 1, size);
        taskMapper.selectPageWithAttachments(pageParam, userId, doneStr, startDate, endDate, keyword, tagId);

        List<TaskDto.TaskResponse> items = pageParam.getRecords().stream()
                .map(t -> enrichAnime(TaskDto.TaskResponse.from(t)))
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
        TaskDto.TaskResponse resp = enrichAnime(TaskDto.TaskResponse.from(findOwned(userId, id)));
        attachTags(java.util.List.of(resp));
        return resp;
    }

    /** 查询有任务的所有日期（用于前端日期列表/日历） */
    public List<LocalDate> listDates(Long userId) {
        return taskMapper.selectDistinctDates(userId);
    }

    // -------- 写操作 --------

    @Transactional
    public TaskDto.TaskResponse create(Long userId, TaskDto.CreateRequest req) {
        // taskDate 不传则默认今天
        LocalDate taskDate = req.getTaskDate() != null ? req.getTaskDate() : LocalDate.now();

        Task task = Task.builder()
                .userId(userId)
                .text(req.getText())
                .done(Boolean.TRUE.equals(req.getDone()))
                .taskDate(taskDate)
                .animeId(req.getAnimeId())
                .isSports(Boolean.TRUE.equals(req.getIsSports()))
                .calories(req.getCalories())
                .duration(req.getDuration())
                .iceCream(calcIceCream(req.getDuration()))
                .remindAt(req.getRemindAt())
                .remindedAt(null)
                .reminderEnabled(Boolean.TRUE.equals(req.getReminderEnabled()) && req.getRemindAt() != null)
                .deleted(0)
                .build();
        taskMapper.insert(task);

        saveAttachments(task.getId(), req.getImages(), req.getLinks());
        if (req.getTagIds() != null && !req.getTagIds().isEmpty()) {
            tagMapper.insertTaskTags(task.getId(), req.getTagIds());
        }
        TaskDto.TaskResponse resp = enrichAnime(TaskDto.TaskResponse.from(findOwned(userId, task.getId())));
        attachTags(java.util.List.of(resp));
        sseService.push(userId, "task:created", "{\"id\":" + resp.getId() + "}");
        auditService.log(userId, SecurityUtils.currentUser().getUsername(),
                "TASK_CREATE", "task", task.getId(), req.getText(), clientIp());
        return resp;
    }

    @Transactional
    public TaskDto.TaskResponse update(Long userId, Long id, TaskDto.UpdateRequest req) {
        findOwned(userId, id); // 校验归属

        LambdaUpdateWrapper<Task> wrapper = new LambdaUpdateWrapper<Task>()
                .eq(Task::getId, id)
                .eq(Task::getUserId, userId);
        if (req.getText()     != null) wrapper.set(Task::getText,    req.getText());
        if (req.getDone()     != null) wrapper.set(Task::getDone,    req.getDone());
        if (req.getTaskDate() != null) wrapper.set(Task::getTaskDate, req.getTaskDate());
        if (req.getAnimeId()  != null) wrapper.set(Task::getAnimeId,  req.getAnimeId());
        if (req.getIsSports() != null) wrapper.set(Task::getIsSports, req.getIsSports());
        if (req.getCalories() != null) wrapper.set(Task::getCalories, req.getCalories());
        if (req.getDuration() != null) {
            wrapper.set(Task::getDuration, req.getDuration());
            wrapper.set(Task::getIceCream, calcIceCream(req.getDuration()));
        }
        if (req.getReminderEnabled() != null) {
            boolean enabled = Boolean.TRUE.equals(req.getReminderEnabled()) && req.getRemindAt() != null;
            wrapper.set(Task::getReminderEnabled, enabled);
            wrapper.set(Task::getRemindAt, enabled ? req.getRemindAt() : null);
            wrapper.set(Task::getRemindedAt, null);
        } else if (req.getRemindAt() != null) {
            wrapper.set(Task::getRemindAt, req.getRemindAt());
            wrapper.set(Task::getRemindedAt, null);
        }
        taskMapper.update(null, wrapper);

        if (req.getImages() != null) {
            diffImages(id, req.getImages());
        }
        if (req.getLinks() != null) {
            diffLinks(id, req.getLinks());
        }
        if (req.getTagIds() != null) {
            // 全量替换：先清空再插入
            tagMapper.deleteTaskTagsByTask(id);
            if (!req.getTagIds().isEmpty()) {
                tagMapper.insertTaskTags(id, req.getTagIds());
            }
        }

        TaskDto.TaskResponse resp = enrichAnime(TaskDto.TaskResponse.from(findOwned(userId, id)));
        attachTags(java.util.List.of(resp));
        sseService.push(userId, "task:updated", "{\"id\":" + resp.getId() + "}");
        auditService.log(userId, SecurityUtils.currentUser().getUsername(),
                "TASK_UPDATE", "task", id, null, clientIp());
        return resp;
    }

    @Transactional
    public TaskDto.TaskResponse toggle(Long userId, Long id) {
        Task task = findOwned(userId, id);
        boolean newDone = !Boolean.TRUE.equals(task.getDone());
        taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                .eq(Task::getId, id)
                .eq(Task::getUserId, userId)
                .set(Task::getDone, newDone));
        TaskDto.TaskResponse resp = enrichAnime(TaskDto.TaskResponse.from(findOwned(userId, id)));
        attachTags(java.util.List.of(resp));
        sseService.push(userId, "task:updated", "{\"id\":" + resp.getId() + "}");
        auditService.log(userId, SecurityUtils.currentUser().getUsername(),
                "TASK_TOGGLE", "task", id, String.valueOf(newDone), clientIp());
        return resp;
    }

    /**
     * 从 Todo 界面直接更新关联番剧的进度和链接，并同步到番剧表
     */
    @Transactional
    public TaskDto.TaskResponse updateLinkedAnime(Long userId, Long taskId,
                                                  TaskDto.LinkedAnimeUpdateRequest req) {
        Task task = findOwned(userId, taskId);
        if (task.getAnimeId() == null) {
            throw new com.todo.exception.NotFoundException("该任务未关联番剧");
        }
        Anime anime = animeMapper.selectById(task.getAnimeId());
        if (anime == null || !anime.getUserId().equals(userId) || anime.getDeleted() == 1) {
            throw new com.todo.exception.NotFoundException("关联番剧不存在");
        }

        var wrapper = new LambdaUpdateWrapper<Anime>()
                .eq(Anime::getId, anime.getId());

        if (req.getCurrentEp() != null) {
            if (anime.getTotalEp() != null && anime.getTotalEp() > 0
                    && req.getCurrentEp() > anime.getTotalEp()) {
                throw new com.todo.exception.BusinessException(
                        "进度不能超过总集数（" + anime.getTotalEp() + "话）");
            }
            wrapper.set(Anime::getCurrentEp, req.getCurrentEp());
        }
        if (req.getSiteUrl() != null) {
            wrapper.set(Anime::getSiteUrl, req.getSiteUrl());
        }

        animeMapper.update(null, wrapper);
        return enrichAnime(TaskDto.TaskResponse.from(findOwned(userId, taskId)));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        findOwned(userId, id);
        taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                .eq(Task::getId, id)
                .eq(Task::getUserId, userId)
                .set(Task::getDeleted, 1)
                .set(Task::getDeletedAt, LocalDateTime.now()));
        sseService.push(userId, "task:deleted", "{\"id\":" + id + "}");
        auditService.log(userId, SecurityUtils.currentUser().getUsername(),
                "TASK_DELETE", "task", id, null, clientIp());
    }

    @Transactional
    public int clearCompleted(Long userId) {
        return taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                .eq(Task::getUserId, userId)
                .eq(Task::getDone, 1)
                .eq(Task::getDeleted, 0)
                .set(Task::getDeleted, 1)
                .set(Task::getDeletedAt, LocalDateTime.now()));
    }

    /** 撤销删除（恢复软删任务） */
    @Transactional
    public TaskDto.TaskResponse restore(Long userId, Long id) {
        Task task = taskMapper.selectByIdIgnoreLogic(id);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new NotFoundException("任务不存在");
        }
        taskMapper.restoreById(id, userId);
        TaskDto.TaskResponse resp = enrichAnime(TaskDto.TaskResponse.from(findOwned(userId, id)));
        attachTags(java.util.List.of(resp));
        return resp;
    }

    /** 复制任务到指定日期：text/animeId/isSports/calories/duration/tags 都复制，done=false */
    @Transactional
    public TaskDto.TaskResponse copyToDate(Long userId, Long id, LocalDate target) {
        Task source = findOwned(userId, id);
        if (target == null) target = LocalDate.now();

        Task copy = Task.builder()
                .userId(userId)
                .text(source.getText())
                .done(false)
                .taskDate(target)
                .animeId(source.getAnimeId())
                .isSports(Boolean.TRUE.equals(source.getIsSports()))
                .calories(source.getCalories())
                .duration(source.getDuration())
                .iceCream(calcIceCream(source.getDuration()))
                .remindAt(null)
                .remindedAt(null)
                .reminderEnabled(false)
                .deleted(0)
                .build();
        taskMapper.insert(copy);

        // 复制 tag 关联
        java.util.List<Long> tagIds = tagMapper.selectTagIdsByTask(id);
        if (!tagIds.isEmpty()) {
            tagMapper.insertTaskTags(copy.getId(), tagIds);
        }

        TaskDto.TaskResponse resp = enrichAnime(TaskDto.TaskResponse.from(findOwned(userId, copy.getId())));
        attachTags(java.util.List.of(resp));
        return resp;
    }

    /** 批量操作 */
    @Transactional
    public int bulkAction(Long userId, TaskDto.BulkActionRequest req) {
        if (req.getTaskIds() == null || req.getTaskIds().isEmpty()) return 0;

        return switch (req.getAction()) {
            case "complete" -> taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                    .eq(Task::getUserId, userId)
                    .eq(Task::getDeleted, 0)
                    .in(Task::getId, req.getTaskIds())
                    .set(Task::getDone, true));
            case "uncomplete" -> taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                    .eq(Task::getUserId, userId)
                    .eq(Task::getDeleted, 0)
                    .in(Task::getId, req.getTaskIds())
                    .set(Task::getDone, false));
            case "delete" -> taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                    .eq(Task::getUserId, userId)
                    .eq(Task::getDeleted, 0)
                    .in(Task::getId, req.getTaskIds())
                    .set(Task::getDeleted, 1)
                    .set(Task::getDeletedAt, LocalDateTime.now()));
            case "change-date" -> {
                if (req.getNewDate() == null) {
                    throw new com.todo.exception.BusinessException("change-date 需要传 newDate");
                }
                yield taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                        .eq(Task::getUserId, userId)
                        .eq(Task::getDeleted, 0)
                        .in(Task::getId, req.getTaskIds())
                        .set(Task::getTaskDate, req.getNewDate()));
            }
            case "add-tag" -> {
                if (req.getTagId() == null) {
                    throw new com.todo.exception.BusinessException("add-tag 需要传 tagId");
                }
                int count = 0;
                for (Long tid : req.getTaskIds()) {
                    Task t = taskMapper.selectById(tid);
                    if (t == null || !t.getUserId().equals(userId) || t.getDeleted() == 1) continue;
                    java.util.List<Long> existing = tagMapper.selectTagIdsByTask(tid);
                    if (!existing.contains(req.getTagId())) {
                        tagMapper.insertTaskTags(tid, java.util.List.of(req.getTagId()));
                        count++;
                    }
                }
                yield count;
            }
            case "remove-tag" -> {
                if (req.getTagId() == null) {
                    throw new com.todo.exception.BusinessException("remove-tag 需要传 tagId");
                }
                // 仅删除指定 tag 关联（不影响其他 tag）
                int count = 0;
                for (Long tid : req.getTaskIds()) {
                    int n = tagMapper.deleteTaskTagPair(tid, req.getTagId());
                    count += n;
                }
                yield count;
            }
            default -> throw new com.todo.exception.BusinessException("不支持的批量动作: " + req.getAction());
        };
    }

    /** 批量操作后向其他设备推送刷新事件 */
    public void pushBulkSync(Long userId, String action) {
        sseService.push(userId, "task:bulk", "{\"action\":\"" + action + "\"}");
    }

    // ══════════════════════════════════════════════════════
    //  全文搜索（v3.8）
    // ══════════════════════════════════════════════════════

    /**
     * 全文搜索任务，按相关性排序。
     * 混合使用 PostgreSQL tsvector 全文检索 + ILIKE trigram 模糊匹配，
     * 兼顾英文/数字精确搜索和中文模糊匹配。
     */
    public TaskDto.SearchResult searchByFullText(Long userId, String query, int page, int size) {
        if (query == null || query.isBlank()) {
            return new TaskDto.SearchResult(java.util.List.of(), 0, query != null ? query : "", 0.0);
        }

        // 先查总数
        long total = taskMapper.countByFullText(userId, query);
        if (total == 0) {
            return new TaskDto.SearchResult(java.util.List.of(), 0, query, 0.0);
        }

        // 查全量数据（MyBatis 的 LEFT JOIN 分页不准，用内存分页）
        List<Task> all = taskMapper.selectByFullText(userId, query);
        double maxRank = all.stream()
                .mapToDouble(t -> t.getRank() != null ? t.getRank() : 0.0)
                .max()
                .orElse(0.0);

        // 内存分页
        int offset = page * size;
        int end = Math.min(offset + size, all.size());
        List<Task> pageTasks = offset >= all.size() ? java.util.List.of() : all.subList(offset, end);

        // 去重转换（LEFT JOIN 可能产生重复行）
        List<TaskDto.TaskResponse> items = pageTasks.stream()
                .distinct()
                .map(t -> enrichAnime(TaskDto.TaskResponse.from(t)))
                .toList();
        attachTags(items);

        return TaskDto.SearchResult.builder()
                .items(items)
                .total(total)
                .query(query)
                .maxRank(maxRank)
                .build();
    }

    /** 当天统计：冰淇淋 + 卡路里（SQL 聚合，不拉全量行） */
    public TaskDto.DayStats dayStats(Long userId, java.time.LocalDate date) {
        if (date == null) date = java.time.LocalDate.now();
        return taskMapper.selectDayStats(userId, date);
    }

    /** 所有已完成 Sports 任务的总消耗（SQL 聚合，不拉全量行） */
    public TaskDto.DayStats totalSportsStats(Long userId) {
        return taskMapper.selectTotalSportsStats(userId);
    }

    public TaskStats stats(Long userId) {
        long active = taskMapper.selectCount(new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId).eq(Task::getDone, 0).eq(Task::getDeleted, 0));
        long done = taskMapper.selectCount(new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId).eq(Task::getDone, 1).eq(Task::getDeleted, 0));
        return new TaskStats(active + done, active, done);
    }

    // -------- 私有工具 --------

    /** 给一组任务批量挂上标签数据 */
    private void attachTags(List<TaskDto.TaskResponse> tasks) {
        if (tasks == null || tasks.isEmpty()) return;
        List<Long> ids = tasks.stream().map(TaskDto.TaskResponse::getId).toList();
        java.util.List<com.todo.dto.TagDto.TaskTagRow> rows = tagMapper.selectTagsForTasks(ids);
        java.util.Map<Long, java.util.List<com.todo.dto.TagDto.TagResponse>> grouped = new java.util.HashMap<>();
        for (com.todo.dto.TagDto.TaskTagRow row : rows) {
            grouped.computeIfAbsent(row.getTaskId(), k -> new java.util.ArrayList<>())
                   .add(new com.todo.dto.TagDto.TagResponse(row.getTagId(), row.getTagName(), row.getTagColor()));
        }
        for (TaskDto.TaskResponse t : tasks) {
            t.setTags(grouped.getOrDefault(t.getId(), java.util.List.of()));
        }
    }

    /** 补充关联番剧的摘要信息 */
    private TaskDto.TaskResponse enrichAnime(TaskDto.TaskResponse resp) {
        if (resp.getAnimeId() == null) return resp;
        Anime anime = animeMapper.selectById(resp.getAnimeId());
        if (anime != null && anime.getDeleted() == 0) {
            resp.setAnime(TaskDto.AnimeInfo.builder()
                    .id(anime.getId())
                    .name(anime.getName())
                    .coverUrl(anime.getCoverUrl())
                    .siteUrl(anime.getSiteUrl())
                    .currentEp(anime.getCurrentEp())
                    .totalEp(anime.getTotalEp())
                    .status(anime.getStatus())
                    .build());
        }
        return resp;
    }

    private Task findOwned(Long userId, Long id) {
        Task task = taskMapper.selectByIdWithAttachments(id, userId);
        if (task == null) throw new NotFoundException("任务不存在");
        return task;
    }

    private void saveAttachments(Long taskId, List<TaskDto.ImageRef> images, List<TaskDto.LinkRef> links) {
        if (images != null) saveImages(taskId, images);
        if (links  != null) saveLinks(taskId, links);
    }

    /**
     * 图片增量 diff：
     *  - 新增：req 中有 url 但 DB 里没有 → insert
     *  - 删除：DB 里有但 req 中没有 → delete
     *  - 保留：两边都有 → 仅更新 sortOrder（避免不必要写入）
     */
    private void diffImages(Long taskId, List<TaskDto.ImageRef> newList) {
        List<TaskImage> existing = imageMapper.selectList(
                new LambdaQueryWrapper<TaskImage>().eq(TaskImage::getTaskId, taskId));
        java.util.Set<String> existingUrls = existing.stream()
                .map(TaskImage::getUrl).collect(java.util.stream.Collectors.toSet());
        java.util.Set<String> newUrls = newList.stream()
                .map(TaskDto.ImageRef::getUrl).collect(java.util.stream.Collectors.toSet());

        // 删除不再需要的
        existing.stream()
                .filter(i -> !newUrls.contains(i.getUrl()))
                .forEach(i -> imageMapper.deleteById(i.getId()));

        // 新增 / 更新 sortOrder
        for (int i = 0; i < newList.size(); i++) {
            TaskDto.ImageRef ref = newList.get(i);
            if (!existingUrls.contains(ref.getUrl())) {
                imageMapper.insert(TaskImage.builder()
                        .taskId(taskId).url(ref.getUrl())
                        .filename(ref.getFilename()).size(ref.getSize())
                        .sortOrder(i).build());
            } else {
                // 只更新 sortOrder
                final int order = i;
                existing.stream()
                        .filter(img -> img.getUrl().equals(ref.getUrl()))
                        .findFirst()
                        .ifPresent(img -> imageMapper.update(null,
                                new LambdaUpdateWrapper<TaskImage>()
                                        .eq(TaskImage::getId, img.getId())
                                        .set(TaskImage::getSortOrder, order)));
            }
        }
    }

    /**
     * 链接增量 diff：逻辑同 diffImages
     */
    private void diffLinks(Long taskId, List<TaskDto.LinkRef> newList) {
        List<TaskLink> existing = linkMapper.selectList(
                new LambdaQueryWrapper<TaskLink>().eq(TaskLink::getTaskId, taskId));
        java.util.Set<String> existingUrls = existing.stream()
                .map(TaskLink::getUrl).collect(java.util.stream.Collectors.toSet());
        java.util.Set<String> newUrls = newList.stream()
                .map(TaskDto.LinkRef::getUrl).collect(java.util.stream.Collectors.toSet());

        // 删除不再需要的
        existing.stream()
                .filter(l -> !newUrls.contains(l.getUrl()))
                .forEach(l -> linkMapper.deleteById(l.getId()));

        // 新增 / 更新 sortOrder & title
        for (int i = 0; i < newList.size(); i++) {
            TaskDto.LinkRef ref = newList.get(i);
            if (!existingUrls.contains(ref.getUrl())) {
                linkMapper.insert(TaskLink.builder()
                        .taskId(taskId).url(ref.getUrl())
                        .title(ref.getTitle()).sortOrder(i).build());
            } else {
                final int order = i;
                existing.stream()
                        .filter(l -> l.getUrl().equals(ref.getUrl()))
                        .findFirst()
                        .ifPresent(l -> linkMapper.update(null,
                                new LambdaUpdateWrapper<TaskLink>()
                                        .eq(TaskLink::getId, l.getId())
                                        .set(TaskLink::getSortOrder, order)
                                        .set(TaskLink::getTitle, ref.getTitle())));
            }
        }
    }

    private void saveImages(Long taskId, List<TaskDto.ImageRef> images) {
        for (int i = 0; i < images.size(); i++) {
            TaskDto.ImageRef ref = images.get(i);
            imageMapper.insert(TaskImage.builder()
                    .taskId(taskId).url(ref.getUrl())
                    .filename(ref.getFilename()).size(ref.getSize())
                    .sortOrder(i).build());
        }
    }

    private void saveLinks(Long taskId, List<TaskDto.LinkRef> links) {
        for (int i = 0; i < links.size(); i++) {
            TaskDto.LinkRef ref = links.get(i);
            linkMapper.insert(TaskLink.builder()
                    .taskId(taskId).url(ref.getUrl())
                    .title(ref.getTitle()).sortOrder(i).build());
        }
    }

    public record TaskStats(long total, long active, long done) {}

    private String clientIp() {
        try {
            HttpServletRequest req = ((ServletRequestAttributes)
                    RequestContextHolder.currentRequestAttributes()).getRequest();
            String ip = req.getHeader("X-Forwarded-For");
            return (ip != null && !ip.isBlank()) ? ip.split(",")[0].trim() : req.getRemoteAddr();
        } catch (Exception e) {
            return null;
        }
    }
}
