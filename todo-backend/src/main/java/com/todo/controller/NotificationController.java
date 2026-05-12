package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.entity.Notification;
import com.todo.security.SecurityUtils;
import com.todo.service.NotificationService;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ApiResponse<List<Notification>> list() {
        Long userId = SecurityUtils.currentUserId();
        return ApiResponse.success(notificationService.list(userId));
    }

    @Hidden  // Map 返回类型会导致 SpringDoc NPE
    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unreadCount() {
        Long userId = SecurityUtils.currentUserId();
        return ApiResponse.success(Map.of("count", notificationService.unreadCount(userId)));
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable Long id) {
        notificationService.markRead(id, SecurityUtils.currentUserId());
        return ApiResponse.success(null);
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> markAllRead() {
        notificationService.markAllRead(SecurityUtils.currentUserId());
        return ApiResponse.success(null);
    }
}
