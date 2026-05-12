package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.TaskDto;
import com.todo.security.SecurityUtils;
import com.todo.service.TaskService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public ApiResponse<TaskDto.PageResult> list(
            @RequestParam(defaultValue = "all")  String filter,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long tagId,
            @RequestParam(defaultValue = "0")    int page,
            @RequestParam(defaultValue = "50")   int size
    ) {
        // 关键词搜索时忽略日期范围（搜全部）
        if (keyword != null && !keyword.isBlank()) {
            startDate = null;
            endDate = null;
        }
        return ApiResponse.success(
                taskService.list(SecurityUtils.currentUserId(), filter, startDate, endDate, keyword, tagId, page, size)
        );
    }

    /** 查询有任务的所有日期，用于前端渲染日期导航 */
    @GetMapping("/dates")
    public ApiResponse<List<LocalDate>> dates() {
        return ApiResponse.success(taskService.listDates(SecurityUtils.currentUserId()));
    }

    @GetMapping("/day-stats")
    public ApiResponse<TaskDto.DayStats> dayStats(
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            java.time.LocalDate date) {
        if (date == null) date = java.time.LocalDate.now();
        return ApiResponse.success(taskService.dayStats(SecurityUtils.currentUserId(), date));
    }

    @GetMapping("/sports-stats")
    public ApiResponse<TaskDto.DayStats> totalSportsStats() {
        return ApiResponse.success(taskService.totalSportsStats(SecurityUtils.currentUserId()));
    }

    @GetMapping("/stats")
    public ApiResponse<TaskService.TaskStats> stats() {
        return ApiResponse.success(taskService.stats(SecurityUtils.currentUserId()));
    }

    @GetMapping("/{id}")
    public ApiResponse<TaskDto.TaskResponse> get(@PathVariable Long id) {
        return ApiResponse.success(taskService.get(SecurityUtils.currentUserId(), id));
    }

    @PostMapping
    public ApiResponse<TaskDto.TaskResponse> create(@Valid @RequestBody TaskDto.CreateRequest req) {
        return ApiResponse.success("创建成功", taskService.create(SecurityUtils.currentUserId(), req));
    }

    @PutMapping("/{id}")
    public ApiResponse<TaskDto.TaskResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody TaskDto.UpdateRequest req) {
        return ApiResponse.success("更新成功", taskService.update(SecurityUtils.currentUserId(), id, req));
    }

    @PatchMapping("/{id}/toggle")
    public ApiResponse<TaskDto.TaskResponse> toggle(@PathVariable Long id) {
        return ApiResponse.success(taskService.toggle(SecurityUtils.currentUserId(), id));
    }

    /**
     * 从 Todo 界面直接修改关联番剧的进度 / 链接
     * PATCH /tasks/{id}/linked-anime
     */
    @PatchMapping("/{id}/linked-anime")
    public ApiResponse<TaskDto.TaskResponse> updateLinkedAnime(
            @PathVariable Long id,
            @Valid @RequestBody TaskDto.LinkedAnimeUpdateRequest req) {
        return ApiResponse.success("已同步到番剧",
                taskService.updateLinkedAnime(SecurityUtils.currentUserId(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        taskService.delete(SecurityUtils.currentUserId(), id);
        return ApiResponse.success("已删除", null);
    }

    @Hidden  // Map 返回类型会导致 SpringDoc NPE，需要重构为 DTO
    @DeleteMapping("/completed")
    public ApiResponse<Map<String, Integer>> clearCompleted() {
        int n = taskService.clearCompleted(SecurityUtils.currentUserId());
        return ApiResponse.success(Map.of("deleted", n));
    }

    /** 撤销删除 */
    @PostMapping("/{id}/restore")
    public ApiResponse<TaskDto.TaskResponse> restore(@PathVariable Long id) {
        return ApiResponse.success("已恢复",
                taskService.restore(SecurityUtils.currentUserId(), id));
    }

    /** 复制到指定日期 */
    @PostMapping("/{id}/copy")
    public ApiResponse<TaskDto.TaskResponse> copy(@PathVariable Long id,
                                                  @Valid @RequestBody TaskDto.CopyRequest req) {
        return ApiResponse.success("已复制",
                taskService.copyToDate(SecurityUtils.currentUserId(), id, req.getTaskDate()));
    }

    /** 全文搜索 */
    @GetMapping("/search")
    public ApiResponse<TaskDto.SearchResult> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(
                taskService.searchByFullText(SecurityUtils.currentUserId(), q, page, size));
    }

    /** 批量操作 */
    @PostMapping("/bulk")
    public ApiResponse<TaskDto.BulkActionResponse> bulk(@Valid @RequestBody TaskDto.BulkActionRequest req) {
        Long userId = SecurityUtils.currentUserId();
        int n = taskService.bulkAction(userId, req);
        taskService.pushBulkSync(userId, req.getAction());
        return ApiResponse.success(new TaskDto.BulkActionResponse(n));
    }
}
