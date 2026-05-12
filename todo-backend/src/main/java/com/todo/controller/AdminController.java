package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.AuthDto;
import com.todo.service.AdminService;
import com.todo.service.AuthService;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final AuthService  authService;

    /** 获取所有用户 */
    @GetMapping("/users")
    public ApiResponse<List<AuthDto.UserInfo>> listUsers() {
        return ApiResponse.success(adminService.listAllUsers());
    }

    /** 修改用户角色 */
    @Hidden
    @PatchMapping("/users/{userId}/role")
    public ApiResponse<Void> updateRole(
            @PathVariable Long userId,
            @RequestBody Map<String, String> body) {
        adminService.updateRole(userId, body.get("role"));
        return ApiResponse.success("角色已更新", null);
    }

    /** 查询注册开关状态 */
    @Hidden
    @GetMapping("/settings/registration")
    public ApiResponse<Map<String, Object>> getRegistrationStatus() {
        return ApiResponse.success(Map.of(
                "open", authService.isRegistrationOpen(),
                "inviteRequired", authService.isInviteRequired()));
    }

    /** 修改注册开关 */
    @Hidden
    @PatchMapping("/settings/registration")
    public ApiResponse<Void> setRegistrationStatus(@RequestBody Map<String, Object> body) {
        if (body.containsKey("open")) {
            boolean open = Boolean.TRUE.equals(body.get("open"));
            authService.setRegistrationOpen(open);
        }
        if (body.containsKey("inviteRequired")) {
            boolean required = Boolean.TRUE.equals(body.get("inviteRequired"));
            authService.setInviteRequired(required);
        }
        return ApiResponse.success("设置已更新", null);
    }

    /** 禁用账户 */
    @PatchMapping("/users/{userId}/disable")
    public ApiResponse<Void> disableUser(@PathVariable Long userId) {
        adminService.disableUser(userId);
        return ApiResponse.success("账户已禁用", null);
    }

    /** 启用账户 */
    @PatchMapping("/users/{userId}/enable")
    public ApiResponse<Void> enableUser(@PathVariable Long userId) {
        adminService.enableUser(userId);
        return ApiResponse.success("账户已启用", null);
    }
}
