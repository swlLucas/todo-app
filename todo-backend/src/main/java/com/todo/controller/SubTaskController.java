package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.SubTaskDto;
import com.todo.security.SecurityUtils;
import com.todo.service.SubTaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sub-tasks")
@RequiredArgsConstructor
public class SubTaskController {

    private final SubTaskService subTaskService;

    @GetMapping("/task/{taskId}")
    public ApiResponse<List<SubTaskDto.SubTaskResponse>> listByTask(@PathVariable Long taskId) {
        return ApiResponse.success(
                subTaskService.listByTask(SecurityUtils.currentUserId(), taskId));
    }

    @PostMapping("/task/{taskId}")
    public ApiResponse<SubTaskDto.SubTaskResponse> create(
            @PathVariable Long taskId,
            @Valid @RequestBody SubTaskDto.CreateRequest req) {
        return ApiResponse.success("创建成功",
                subTaskService.create(SecurityUtils.currentUserId(), taskId, req));
    }

    @PatchMapping("/{id}/toggle")
    public ApiResponse<SubTaskDto.SubTaskResponse> toggle(@PathVariable Long id) {
        return ApiResponse.success(
                subTaskService.toggle(SecurityUtils.currentUserId(), id));
    }

    @PutMapping("/{id}")
    public ApiResponse<SubTaskDto.SubTaskResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SubTaskDto.UpdateRequest req) {
        return ApiResponse.success("更新成功",
                subTaskService.update(SecurityUtils.currentUserId(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        subTaskService.delete(SecurityUtils.currentUserId(), id);
        return ApiResponse.success("已删除", null);
    }
}
