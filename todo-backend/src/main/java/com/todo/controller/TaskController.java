package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.TaskDto;
import com.todo.security.SecurityUtils;
import com.todo.service.TaskMutationService;
import com.todo.service.TaskQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskQueryService    queryService;
    private final TaskMutationService mutationService;

    @GetMapping
    public ApiResponse<TaskDto.PageResult> list(
            @RequestParam(defaultValue = "all")  String filter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long tagId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        if (keyword != null && !keyword.isBlank()) { startDate = null; endDate = null; }
        return ApiResponse.success(
                queryService.list(SecurityUtils.currentUserId(), filter, startDate, endDate, keyword, tagId, page, size));
    }

    @GetMapping("/dates")
    public ApiResponse<List<LocalDate>> dates() {
        return ApiResponse.success(queryService.listDates(SecurityUtils.currentUserId()));
    }

    @GetMapping("/day-stats")
    public ApiResponse<TaskDto.DayStats> dayStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return ApiResponse.success(queryService.dayStats(SecurityUtils.currentUserId(), date));
    }

    @GetMapping("/sports-stats")
    public ApiResponse<TaskDto.DayStats> totalSportsStats() {
        return ApiResponse.success(queryService.totalSportsStats(SecurityUtils.currentUserId()));
    }

    @GetMapping("/stats")
    public ApiResponse<TaskDto.TaskStats> stats() {
        return ApiResponse.success(queryService.stats(SecurityUtils.currentUserId()));
    }

    @GetMapping("/{id}")
    public ApiResponse<TaskDto.TaskResponse> get(@PathVariable Long id) {
        return ApiResponse.success(queryService.get(SecurityUtils.currentUserId(), id));
    }

    @PostMapping
    public ApiResponse<TaskDto.TaskResponse> create(@Valid @RequestBody TaskDto.CreateRequest req) {
        return ApiResponse.success("创建成功", mutationService.create(SecurityUtils.currentUserId(), req));
    }

    @PutMapping("/{id}")
    public ApiResponse<TaskDto.TaskResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody TaskDto.UpdateRequest req) {
        return ApiResponse.success("更新成功", mutationService.update(SecurityUtils.currentUserId(), id, req));
    }

    @PatchMapping("/{id}/toggle")
    public ApiResponse<TaskDto.TaskResponse> toggle(@PathVariable Long id) {
        return ApiResponse.success(mutationService.toggle(SecurityUtils.currentUserId(), id));
    }

    @PatchMapping("/{id}/linked-anime")
    public ApiResponse<TaskDto.TaskResponse> updateLinkedAnime(
            @PathVariable Long id,
            @Valid @RequestBody TaskDto.LinkedAnimeUpdateRequest req) {
        return ApiResponse.success("已同步到番剧",
                mutationService.updateLinkedAnime(SecurityUtils.currentUserId(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        mutationService.delete(SecurityUtils.currentUserId(), id);
        return ApiResponse.success("已删除", null);
    }

    @DeleteMapping("/completed")
    public ApiResponse<TaskDto.ClearCompletedResponse> clearCompleted() {
        int n = mutationService.clearCompleted(SecurityUtils.currentUserId());
        return ApiResponse.success(new TaskDto.ClearCompletedResponse(n));
    }

    @GetMapping("/trash")
    public ApiResponse<List<TaskDto.TaskResponse>> trash() {
        return ApiResponse.success(queryService.trash(SecurityUtils.currentUserId()));
    }

    @DeleteMapping("/trash/purge")
    public ApiResponse<TaskDto.ClearCompletedResponse> purgeTrash() {
        int n = mutationService.purgeTrash(SecurityUtils.currentUserId());
        return ApiResponse.success(new TaskDto.ClearCompletedResponse(n));
    }

    @PostMapping("/{id}/restore")
    public ApiResponse<TaskDto.TaskResponse> restore(@PathVariable Long id) {
        return ApiResponse.success("已恢复", mutationService.restore(SecurityUtils.currentUserId(), id));
    }

    @PostMapping("/{id}/copy")
    public ApiResponse<TaskDto.TaskResponse> copy(@PathVariable Long id,
                                                  @Valid @RequestBody TaskDto.CopyRequest req) {
        return ApiResponse.success("已复制",
                mutationService.copyToDate(SecurityUtils.currentUserId(), id, req.getTaskDate()));
    }

    @GetMapping("/search")
    public ApiResponse<TaskDto.SearchResult> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(
                queryService.searchByFullText(SecurityUtils.currentUserId(), q, page, size));
    }

    @PostMapping("/bulk")
    public ApiResponse<TaskDto.BulkActionResponse> bulk(@Valid @RequestBody TaskDto.BulkActionRequest req) {
        Long userId = SecurityUtils.currentUserId();
        int n = mutationService.bulkAction(userId, req);
        mutationService.pushBulkSync(userId, req.getAction());
        return ApiResponse.success(new TaskDto.BulkActionResponse(n));
    }

    @PatchMapping("/reorder")
    public ApiResponse<Void> reorder(@Valid @RequestBody TaskDto.ReorderRequest req) {
        mutationService.reorder(SecurityUtils.currentUserId(), req.getTaskIds());
        return ApiResponse.success("排序已更新", null);
    }
}
