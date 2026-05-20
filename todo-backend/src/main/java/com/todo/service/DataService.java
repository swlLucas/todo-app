package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.todo.config.AppConstants;
import com.todo.dto.DataDto;
import com.todo.dto.TagDto;
import com.todo.entity.*;
import com.todo.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DataService {

    private final TaskMapper      taskMapper;
    private final TaskImageMapper imageMapper;
    private final TaskLinkMapper  linkMapper;
    private final TagMapper       tagMapper;

    private static Integer calcIceCream(Integer duration) {
        if (duration == null || duration <= 0) return 0;
        return (int) Math.ceil((double) duration / AppConstants.MINUTES_PER_ICECREAM);
    }

    public DataDto.JsonExport exportJson(Long userId) {
        List<Task> tasks = taskMapper.selectList(new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId)
                .eq(Task::getDeleted, 0)
                .orderByAsc(Task::getTaskDate, Task::getCreatedAt));

        if (tasks.isEmpty()) {
            return DataDto.JsonExport.builder()
                    .exportedAt(LocalDateTime.now()).version(1).tasks(List.of()).build();
        }

        List<Long> taskIds = tasks.stream().map(Task::getId).toList();

        // 批量拉取 tag 信息
        List<TagDto.TaskTagRow> tagRows = tagMapper.selectTagsForTasks(taskIds);
        Map<Long, List<String>> tagsByTask = new HashMap<>();
        for (TagDto.TaskTagRow row : tagRows) {
            tagsByTask.computeIfAbsent(row.getTaskId(), k -> new ArrayList<>()).add(row.getTagName());
        }

        // 批量拉取图片和链接
        Map<Long, List<TaskImage>> imagesByTask = imageMapper
                .selectList(new LambdaQueryWrapper<TaskImage>().in(TaskImage::getTaskId, taskIds))
                .stream().collect(Collectors.groupingBy(TaskImage::getTaskId));
        Map<Long, List<TaskLink>> linksByTask = linkMapper
                .selectList(new LambdaQueryWrapper<TaskLink>().in(TaskLink::getTaskId, taskIds))
                .stream().collect(Collectors.groupingBy(TaskLink::getTaskId));

        List<DataDto.ExportTask> exportTasks = tasks.stream().map(task -> DataDto.ExportTask.builder()
                .text(task.getText())
                .done(task.getDone())
                .taskDate(task.getTaskDate())
                .isSports(Boolean.TRUE.equals(task.getIsSports()))
                .sportType(task.getSportType())
                .calories(task.getCalories())
                .duration(task.getDuration())
                .images(imagesByTask.getOrDefault(task.getId(), List.of()).stream()
                        .map(i -> new DataDto.ImageExport(i.getUrl(), i.getFilename())).toList())
                .links(linksByTask.getOrDefault(task.getId(), List.of()).stream()
                        .map(l -> new DataDto.LinkExport(l.getUrl(), l.getTitle())).toList())
                .tags(tagsByTask.getOrDefault(task.getId(), List.of()))
                .createdAt(task.getCreatedAt())
                .build()
        ).toList();

        return DataDto.JsonExport.builder()
                .exportedAt(LocalDateTime.now())
                .version(1)
                .tasks(exportTasks)
                .build();
    }

    @Transactional
    public DataDto.ImportResult importJson(Long userId, DataDto.JsonExport data) {
        if (data.getTasks() == null || data.getTasks().isEmpty()) {
            return new DataDto.ImportResult(0, 0);
        }

        // 预载用户已有标签（name → id）
        Map<String, Long> existingTags = tagMapper.selectList(
                        new LambdaQueryWrapper<Tag>().eq(Tag::getUserId, userId))
                .stream().collect(Collectors.toMap(Tag::getName, Tag::getId, (a, b) -> a));
        int tagsCreated = 0;
        int imported = 0;

        for (DataDto.ExportTask et : data.getTasks()) {
            if (et.getText() == null || et.getText().isBlank()) continue;

            Task task = Task.builder()
                    .userId(userId)
                    .text(et.getText().trim())
                    .done(Boolean.TRUE.equals(et.getDone()))
                    .taskDate(et.getTaskDate() != null ? et.getTaskDate() : LocalDate.now())
                    .isSports(Boolean.TRUE.equals(et.getIsSports()))
                    .sportType(Boolean.TRUE.equals(et.getIsSports()) ? et.getSportType() : null)
                    .calories(et.getCalories())
                    .duration(et.getDuration())
                    .iceCream(calcIceCream(et.getDuration()))
                    .deleted(0)
                    .build();
            taskMapper.insert(task);

            if (et.getImages() != null) {
                for (int i = 0; i < et.getImages().size(); i++) {
                    DataDto.ImageExport ie = et.getImages().get(i);
                    if (ie.getUrl() == null || ie.getUrl().isBlank()) continue;
                    imageMapper.insert(TaskImage.builder()
                            .taskId(task.getId()).url(ie.getUrl())
                            .filename(ie.getFilename()).sortOrder(i).build());
                }
            }
            if (et.getLinks() != null) {
                for (int i = 0; i < et.getLinks().size(); i++) {
                    DataDto.LinkExport le = et.getLinks().get(i);
                    if (le.getUrl() == null || le.getUrl().isBlank()) continue;
                    linkMapper.insert(TaskLink.builder()
                            .taskId(task.getId()).url(le.getUrl())
                            .title(le.getTitle()).sortOrder(i).build());
                }
            }
            if (et.getTags() != null && !et.getTags().isEmpty()) {
                List<Long> tagIds = new ArrayList<>();
                for (String tagName : et.getTags()) {
                    if (tagName == null || tagName.isBlank()) continue;
                    Long tagId = existingTags.get(tagName);
                    if (tagId == null) {
                        Tag newTag = Tag.builder().userId(userId).name(tagName).color("gray").build();
                        tagMapper.insert(newTag);
                        existingTags.put(tagName, newTag.getId());
                        tagId = newTag.getId();
                        tagsCreated++;
                    }
                    tagIds.add(tagId);
                }
                if (!tagIds.isEmpty()) {
                    tagMapper.insertTaskTags(task.getId(), tagIds);
                }
            }
            imported++;
        }
        return new DataDto.ImportResult(imported, tagsCreated);
    }
}
