package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.todo.dto.TaskDto;
import com.todo.entity.Anime;
import com.todo.entity.Task;
import com.todo.entity.TaskImage;
import com.todo.entity.TaskLink;
import com.todo.exception.NotFoundException;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskMutationService {

    private static final int MINUTES_PER_ICECREAM = 45;

    private final TaskMapper       taskMapper;
    private final TaskImageMapper  imageMapper;
    private final TaskLinkMapper   linkMapper;
    private final AnimeMapper      animeMapper;
    private final TaskQueryService queryService;
    private final SseService       sseService;
    private final AuditService     auditService;

    @Transactional
    public TaskDto.TaskResponse create(Long userId, TaskDto.CreateRequest req) {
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
            queryService.tagMapper.insertTaskTags(task.getId(), req.getTagIds());
        }
        TaskDto.TaskResponse resp = queryService.enrichAnime(
                TaskDto.TaskResponse.from(queryService.findOwned(userId, task.getId())));
        queryService.attachTags(List.of(resp));
        sseService.push(userId, "task:created", "{\"id\":" + resp.getId() + "}");
        auditService.log(userId, SecurityUtils.currentUser().getUsername(),
                "TASK_CREATE", "task", task.getId(), req.getText(), clientIp());
        return resp;
    }

    @Transactional
    public TaskDto.TaskResponse update(Long userId, Long id, TaskDto.UpdateRequest req) {
        queryService.findOwned(userId, id);

        LambdaUpdateWrapper<Task> wrapper = new LambdaUpdateWrapper<Task>()
                .eq(Task::getId, id).eq(Task::getUserId, userId);
        if (req.getText()     != null) wrapper.set(Task::getText,     req.getText());
        if (req.getDone()     != null) wrapper.set(Task::getDone,     req.getDone());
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

        if (req.getImages() != null) diffImages(id, req.getImages());
        if (req.getLinks()  != null) diffLinks(id, req.getLinks());
        if (req.getTagIds() != null) {
            queryService.tagMapper.deleteTaskTagsByTask(id);
            if (!req.getTagIds().isEmpty()) {
                queryService.tagMapper.insertTaskTags(id, req.getTagIds());
            }
        }

        TaskDto.TaskResponse resp = queryService.enrichAnime(
                TaskDto.TaskResponse.from(queryService.findOwned(userId, id)));
        queryService.attachTags(List.of(resp));
        sseService.push(userId, "task:updated", "{\"id\":" + resp.getId() + "}");
        auditService.log(userId, SecurityUtils.currentUser().getUsername(),
                "TASK_UPDATE", "task", id, null, clientIp());
        return resp;
    }

    @Transactional
    public TaskDto.TaskResponse toggle(Long userId, Long id) {
        Task task = queryService.findOwned(userId, id);
        boolean newDone = !Boolean.TRUE.equals(task.getDone());
        taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                .eq(Task::getId, id).eq(Task::getUserId, userId)
                .set(Task::getDone, newDone));
        TaskDto.TaskResponse resp = queryService.enrichAnime(
                TaskDto.TaskResponse.from(queryService.findOwned(userId, id)));
        queryService.attachTags(List.of(resp));
        sseService.push(userId, "task:updated", "{\"id\":" + resp.getId() + "}");
        auditService.log(userId, SecurityUtils.currentUser().getUsername(),
                "TASK_TOGGLE", "task", id, String.valueOf(newDone), clientIp());
        return resp;
    }

    @Transactional
    public TaskDto.TaskResponse updateLinkedAnime(Long userId, Long taskId,
                                                  TaskDto.LinkedAnimeUpdateRequest req) {
        Task task = queryService.findOwned(userId, taskId);
        if (task.getAnimeId() == null) throw new NotFoundException("该任务未关联番剧");
        Anime anime = animeMapper.selectById(task.getAnimeId());
        if (anime == null || !anime.getUserId().equals(userId) || anime.getDeleted() == 1) {
            throw new NotFoundException("关联番剧不存在");
        }

        LambdaUpdateWrapper<Anime> wrapper = new LambdaUpdateWrapper<Anime>()
                .eq(Anime::getId, anime.getId());
        if (req.getCurrentEp() != null) {
            if (anime.getTotalEp() != null && anime.getTotalEp() > 0
                    && req.getCurrentEp() > anime.getTotalEp()) {
                throw new com.todo.exception.BusinessException(
                        "进度不能超过总集数（" + anime.getTotalEp() + "话）");
            }
            wrapper.set(Anime::getCurrentEp, req.getCurrentEp());
        }
        if (req.getSiteUrl() != null) wrapper.set(Anime::getSiteUrl, req.getSiteUrl());
        animeMapper.update(null, wrapper);
        return queryService.enrichAnime(
                TaskDto.TaskResponse.from(queryService.findOwned(userId, taskId)));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        queryService.findOwned(userId, id);
        taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                .eq(Task::getId, id).eq(Task::getUserId, userId)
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

    @Transactional
    public TaskDto.TaskResponse restore(Long userId, Long id) {
        Task task = taskMapper.selectByIdIgnoreLogic(id);
        if (task == null || !task.getUserId().equals(userId)) throw new NotFoundException("任务不存在");
        taskMapper.restoreById(id, userId);
        TaskDto.TaskResponse resp = queryService.enrichAnime(
                TaskDto.TaskResponse.from(queryService.findOwned(userId, id)));
        queryService.attachTags(List.of(resp));
        return resp;
    }

    @Transactional
    public TaskDto.TaskResponse copyToDate(Long userId, Long id, LocalDate target) {
        Task source = queryService.findOwned(userId, id);
        if (target == null) target = LocalDate.now();

        Task copy = Task.builder()
                .userId(userId).text(source.getText()).done(false).taskDate(target)
                .animeId(source.getAnimeId())
                .isSports(Boolean.TRUE.equals(source.getIsSports()))
                .calories(source.getCalories()).duration(source.getDuration())
                .iceCream(calcIceCream(source.getDuration()))
                .remindAt(null).remindedAt(null).reminderEnabled(false).deleted(0)
                .build();
        taskMapper.insert(copy);

        List<Long> tagIds = queryService.tagMapper.selectTagIdsByTask(id);
        if (!tagIds.isEmpty()) queryService.tagMapper.insertTaskTags(copy.getId(), tagIds);

        TaskDto.TaskResponse resp = queryService.enrichAnime(
                TaskDto.TaskResponse.from(queryService.findOwned(userId, copy.getId())));
        queryService.attachTags(List.of(resp));
        return resp;
    }

    @Transactional
    public int bulkAction(Long userId, TaskDto.BulkActionRequest req) {
        if (req.getTaskIds() == null || req.getTaskIds().isEmpty()) return 0;

        return switch (req.getAction()) {
            case "complete" -> taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                    .eq(Task::getUserId, userId).eq(Task::getDeleted, 0)
                    .in(Task::getId, req.getTaskIds()).set(Task::getDone, true));
            case "uncomplete" -> taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                    .eq(Task::getUserId, userId).eq(Task::getDeleted, 0)
                    .in(Task::getId, req.getTaskIds()).set(Task::getDone, false));
            case "delete" -> taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                    .eq(Task::getUserId, userId).eq(Task::getDeleted, 0)
                    .in(Task::getId, req.getTaskIds())
                    .set(Task::getDeleted, 1).set(Task::getDeletedAt, LocalDateTime.now()));
            case "change-date" -> {
                if (req.getNewDate() == null)
                    throw new com.todo.exception.BusinessException("change-date 需要传 newDate");
                yield taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                        .eq(Task::getUserId, userId).eq(Task::getDeleted, 0)
                        .in(Task::getId, req.getTaskIds()).set(Task::getTaskDate, req.getNewDate()));
            }
            case "add-tag" -> {
                if (req.getTagId() == null)
                    throw new com.todo.exception.BusinessException("add-tag 需要传 tagId");
                int count = 0;
                for (Long tid : req.getTaskIds()) {
                    Task t = taskMapper.selectById(tid);
                    if (t == null || !t.getUserId().equals(userId) || t.getDeleted() == 1) continue;
                    List<Long> existing = queryService.tagMapper.selectTagIdsByTask(tid);
                    if (!existing.contains(req.getTagId())) {
                        queryService.tagMapper.insertTaskTags(tid, List.of(req.getTagId()));
                        count++;
                    }
                }
                yield count;
            }
            case "remove-tag" -> {
                if (req.getTagId() == null)
                    throw new com.todo.exception.BusinessException("remove-tag 需要传 tagId");
                int count = 0;
                for (Long tid : req.getTaskIds()) {
                    count += queryService.tagMapper.deleteTaskTagPair(tid, req.getTagId());
                }
                yield count;
            }
            default -> throw new com.todo.exception.BusinessException("不支持的批量动作: " + req.getAction());
        };
    }

    public void pushBulkSync(Long userId, String action) {
        sseService.push(userId, "task:bulk", "{\"action\":\"" + action + "\"}");
    }

    // ── private helpers ──────────────────────────────────────────────

    private static Integer calcIceCream(Integer duration) {
        if (duration == null || duration <= 0) return 0;
        return (int) Math.ceil((double) duration / MINUTES_PER_ICECREAM);
    }

    private void saveAttachments(Long taskId, List<TaskDto.ImageRef> images, List<TaskDto.LinkRef> links) {
        if (images != null) saveImages(taskId, images);
        if (links  != null) saveLinks(taskId, links);
    }

    private void diffImages(Long taskId, List<TaskDto.ImageRef> newList) {
        List<TaskImage> existing = imageMapper.selectList(
                new LambdaQueryWrapper<TaskImage>().eq(TaskImage::getTaskId, taskId));
        java.util.Set<String> existingUrls = existing.stream()
                .map(TaskImage::getUrl).collect(Collectors.toSet());
        java.util.Set<String> newUrls = newList.stream()
                .map(TaskDto.ImageRef::getUrl).collect(Collectors.toSet());

        existing.stream().filter(i -> !newUrls.contains(i.getUrl()))
                .forEach(i -> imageMapper.deleteById(i.getId()));

        for (int i = 0; i < newList.size(); i++) {
            TaskDto.ImageRef ref = newList.get(i);
            if (!existingUrls.contains(ref.getUrl())) {
                imageMapper.insert(TaskImage.builder()
                        .taskId(taskId).url(ref.getUrl())
                        .filename(ref.getFilename()).size(ref.getSize()).sortOrder(i).build());
            } else {
                final int order = i;
                existing.stream().filter(img -> img.getUrl().equals(ref.getUrl())).findFirst()
                        .ifPresent(img -> imageMapper.update(null,
                                new LambdaUpdateWrapper<TaskImage>()
                                        .eq(TaskImage::getId, img.getId())
                                        .set(TaskImage::getSortOrder, order)));
            }
        }
    }

    private void diffLinks(Long taskId, List<TaskDto.LinkRef> newList) {
        List<TaskLink> existing = linkMapper.selectList(
                new LambdaQueryWrapper<TaskLink>().eq(TaskLink::getTaskId, taskId));
        java.util.Set<String> existingUrls = existing.stream()
                .map(TaskLink::getUrl).collect(Collectors.toSet());
        java.util.Set<String> newUrls = newList.stream()
                .map(TaskDto.LinkRef::getUrl).collect(Collectors.toSet());

        existing.stream().filter(l -> !newUrls.contains(l.getUrl()))
                .forEach(l -> linkMapper.deleteById(l.getId()));

        for (int i = 0; i < newList.size(); i++) {
            TaskDto.LinkRef ref = newList.get(i);
            if (!existingUrls.contains(ref.getUrl())) {
                linkMapper.insert(TaskLink.builder()
                        .taskId(taskId).url(ref.getUrl())
                        .title(ref.getTitle()).sortOrder(i).build());
            } else {
                final int order = i;
                existing.stream().filter(l -> l.getUrl().equals(ref.getUrl())).findFirst()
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
                    .filename(ref.getFilename()).size(ref.getSize()).sortOrder(i).build());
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
