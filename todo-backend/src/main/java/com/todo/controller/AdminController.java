package com.todo.controller;

import com.todo.dto.AdminDto;
import com.todo.dto.ApiResponse;
import com.todo.dto.AuthDto;
import com.todo.service.AdminService;
import com.todo.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final AuthService  authService;

    @GetMapping("/users")
    public ApiResponse<List<AuthDto.UserInfo>> listUsers() {
        return ApiResponse.success(adminService.listAllUsers());
    }

    @GetMapping("/dashboard")
    public ApiResponse<AdminDto.DashboardSummary> dashboard() {
        return ApiResponse.success(adminService.dashboardSummary());
    }

    @PostMapping("/notifications/broadcast")
    public ApiResponse<AdminDto.BroadcastResult> broadcast(@RequestBody AdminDto.BroadcastRequest req) {
        int sent = adminService.broadcastSystemNotification(req.getTitle(), req.getContent());
        return ApiResponse.success("通知已广播", new AdminDto.BroadcastResult(sent));
    }

    @PatchMapping("/users/{userId}/role")
    public ApiResponse<Void> updateRole(
            @PathVariable Long userId,
            @RequestBody AdminDto.RoleUpdateRequest req) {
        adminService.updateRole(userId, req.getRole());
        return ApiResponse.success("角色已更新", null);
    }

    @GetMapping("/settings/registration")
    public ApiResponse<AdminDto.RegistrationStatus> getRegistrationStatus() {
        return ApiResponse.success(new AdminDto.RegistrationStatus(
                authService.isRegistrationOpen(), authService.isInviteRequired()));
    }

    @PatchMapping("/settings/registration")
    public ApiResponse<Void> setRegistrationStatus(@RequestBody AdminDto.RegistrationUpdate req) {
        if (req.getOpen() != null)           authService.setRegistrationOpen(req.getOpen());
        if (req.getInviteRequired() != null) authService.setInviteRequired(req.getInviteRequired());
        return ApiResponse.success("设置已更新", null);
    }

    @PatchMapping("/users/{userId}/disable")
    public ApiResponse<Void> disableUser(@PathVariable Long userId) {
        adminService.disableUser(userId);
        return ApiResponse.success("账户已禁用", null);
    }

    @PatchMapping("/users/{userId}/enable")
    public ApiResponse<Void> enableUser(@PathVariable Long userId) {
        adminService.enableUser(userId);
        return ApiResponse.success("账户已启用", null);
    }
}
