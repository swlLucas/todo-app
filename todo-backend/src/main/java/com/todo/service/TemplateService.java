package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.todo.config.AppConstants;
import com.todo.dto.TaskDto;
import com.todo.dto.TemplateDto;
import com.todo.entity.Task;
import com.todo.entity.TaskTemplate;
import com.todo.exception.BusinessException;
import com.todo.exception.NotFoundException;
import com.todo.mapper.TaskMapper;
import com.todo.mapper.TaskTemplateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final TaskTemplateMapper templateMapper;
    private final TaskMapper         taskMapper;

    private static Integer calcIceCream(Integer duration) {
        if (duration == null || duration <= 0) return 0;
        return (int) Math.ceil((double) duration / AppConstants.MINUTES_PER_ICECREAM);
    }

    public List<TemplateDto.TemplateResponse> list(Long userId) {
        return templateMapper.selectList(new LambdaQueryWrapper<TaskTemplate>()
                        .eq(TaskTemplate::getUserId, userId)
                        .orderByAsc(TaskTemplate::getCreatedAt))
                .stream().map(TemplateDto.TemplateResponse::from).toList();
    }

    @Transactional
    public TemplateDto.TemplateResponse create(Long userId, TemplateDto.SaveRequest req) {
        TaskTemplate t = buildTemplate(userId, req);
        templateMapper.insert(t);
        return TemplateDto.TemplateResponse.from(t);
    }

    @Transactional
    public TemplateDto.TemplateResponse update(Long userId, Long id, TemplateDto.SaveRequest req) {
        TaskTemplate t = findOwned(userId, id);
        applyRequest(t, req);
        templateMapper.updateById(t);
        return TemplateDto.TemplateResponse.from(t);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        findOwned(userId, id);
        templateMapper.deleteById(id);
    }

    /** 从单个模板生成任务到指定日期（默认今天） */
    @Transactional
    public TemplateDto.GenerateResult generateFromTemplate(Long userId, Long id, LocalDate date) {
        if (date == null) date = LocalDate.now();
        TaskTemplate t = findOwned(userId, id);
        TaskDto.TaskResponse task = createTaskFromTemplate(userId, t, date);
        return new TemplateDto.GenerateResult(1, List.of(task));
    }

    /** 批量生成：把所有今天适用的模板生成任务（跳过今天已有同名任务） */
    @Transactional
    public TemplateDto.GenerateResult generateToday(Long userId) {
        LocalDate today = LocalDate.now();
        int todayWeekday = today.getDayOfWeek().getValue(); // 1=Mon…7=Sun
        int todayDom     = today.getDayOfMonth();

        List<TaskTemplate> templates = templateMapper.selectList(
                new LambdaQueryWrapper<TaskTemplate>().eq(TaskTemplate::getUserId, userId));

        // 今天已有任务的 text 集合（防止重复生成）
        Set<String> existingTexts = taskMapper.selectList(
                new LambdaQueryWrapper<Task>()
                        .eq(Task::getUserId, userId)
                        .eq(Task::getTaskDate, today)
                        .eq(Task::getDeleted, 0))
                .stream().map(Task::getText).collect(Collectors.toSet());

        List<TaskDto.TaskResponse> created = new ArrayList<>();
        for (TaskTemplate t : templates) {
            if (!appliesToday(t, todayWeekday, todayDom)) continue;
            if (existingTexts.contains(t.getText())) continue;
            created.add(createTaskFromTemplate(userId, t, today));
            existingTexts.add(t.getText()); // 防止同模板重复
        }
        return new TemplateDto.GenerateResult(created.size(), created);
    }

    // ── 私有工具 ────────────────────────────────────────────────────────

    private boolean appliesToday(TaskTemplate t, int weekday, int dom) {
        return switch (t.getRecurrenceType()) {
            case "daily"   -> true;
            case "weekly"  -> weekdaySet(t).contains(weekday);
            case "monthly" -> t.getDayOfMonth() != null && t.getDayOfMonth() == dom;
            default        -> false;
        };
    }

    private Set<Integer> weekdaySet(TaskTemplate t) {
        if (t.getWeekdays() == null || t.getWeekdays().isBlank()) return Set.of();
        return java.util.Arrays.stream(t.getWeekdays().split(","))
                .map(String::trim).filter(s -> !s.isEmpty())
                .map(Integer::parseInt).collect(Collectors.toSet());
    }

    private TaskDto.TaskResponse createTaskFromTemplate(Long userId, TaskTemplate t, LocalDate date) {
        Task task = Task.builder()
                .userId(userId)
                .text(t.getText())
                .done(false)
                .taskDate(date)
                .isSports(Boolean.TRUE.equals(t.getIsSports()))
                .sportType(t.getSportType())
                .calories(t.getCalories())
                .duration(t.getDuration())
                .iceCream(calcIceCream(t.getDuration()))
                .deleted(0)
                .build();
        taskMapper.insert(task);
        return TaskDto.TaskResponse.from(task);
    }

    private TaskTemplate findOwned(Long userId, Long id) {
        TaskTemplate t = templateMapper.selectById(id);
        if (t == null || !t.getUserId().equals(userId)) throw new NotFoundException("模板不存在");
        return t;
    }

    private TaskTemplate buildTemplate(Long userId, TemplateDto.SaveRequest req) {
        TaskTemplate t = new TaskTemplate();
        t.setUserId(userId);
        applyRequest(t, req);
        return t;
    }

    private void applyRequest(TaskTemplate t, TemplateDto.SaveRequest req) {
        t.setName(req.getName());
        t.setText(req.getText());
        t.setIsSports(Boolean.TRUE.equals(req.getIsSports()));
        t.setSportType(Boolean.TRUE.equals(req.getIsSports()) ? normalizeSportType(req.getSportType()) : null);
        t.setCalories(req.getCalories());
        t.setDuration(req.getDuration());
        String recType = req.getRecurrenceType() != null ? req.getRecurrenceType() : "daily";
        t.setRecurrenceType(recType);

        switch (recType) {
            case "weekly" -> {
                if (req.getWeekdays() == null || req.getWeekdays().isEmpty()) {
                    throw new BusinessException("weekly 模板必须指定 weekdays");
                }
                t.setWeekdays(req.getWeekdays().stream()
                        .map(String::valueOf).collect(Collectors.joining(",")));
                t.setDayOfMonth(null);
            }
            case "monthly" -> {
                if (req.getDayOfMonth() == null) {
                    throw new BusinessException("monthly 模板必须指定 dayOfMonth");
                }
                t.setDayOfMonth(req.getDayOfMonth());
                t.setWeekdays(null);
            }
            default -> {
                t.setWeekdays(null);
                t.setDayOfMonth(null);
            }
        }
    }

    private static String normalizeSportType(String sportType) {
        if (sportType == null || sportType.isBlank()) return "other";
        String value = sportType.toLowerCase();
        return switch (value) {
            case "running", "walking", "cycling", "strength", "swimming", "yoga", "ball", "other" -> value;
            default -> throw new BusinessException("不支持的运动类型: " + sportType);
        };
    }
}
