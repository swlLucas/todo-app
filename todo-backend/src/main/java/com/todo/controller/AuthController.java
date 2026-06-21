package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.AuthDto;
import com.todo.security.SecurityUtils;
import com.todo.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<AuthDto.TokenResponse> register(@Valid @RequestBody AuthDto.RegisterRequest req) {
        return ApiResponse.success("注册成功", authService.register(req));
    }

    @PostMapping("/login")
    public ApiResponse<AuthDto.TokenResponse> login(@Valid @RequestBody AuthDto.LoginRequest req) {
        return ApiResponse.success("登录成功", authService.login(req));
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthDto.TokenResponse> refresh(@Valid @RequestBody AuthDto.RefreshRequest req) {
        return ApiResponse.success(authService.refresh(req.getRefreshToken()));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            authService.logout(header.substring(7));
        }
        return ApiResponse.success("已登出", null);
    }

    @GetMapping("/me")
    public ApiResponse<AuthDto.UserInfo> me() {
        com.todo.security.AuthUser u = SecurityUtils.currentUser();
        return ApiResponse.success(new AuthDto.UserInfo(u.getId(), u.getUsername(), null, null, u.getRole()));
    }

    @PatchMapping("/avatar")
    public ApiResponse<AuthDto.UserInfo> updateAvatar(@RequestBody AuthDto.AvatarUpdateRequest req) {
        return ApiResponse.success("头像已更新",
                authService.updateAvatar(SecurityUtils.currentUserId(), req.getAvatarUrl()));
    }

    @PostMapping("/forgot-password")
    public ApiResponse<AuthDto.ForgotPasswordResponse> forgotPassword(
            @Valid @RequestBody AuthDto.ForgotPasswordRequest req) {
        return ApiResponse.success(authService.forgotPassword(req));
    }

    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(
            @Valid @RequestBody AuthDto.ResetPasswordRequest req) {
        authService.resetPassword(req);
        return ApiResponse.success("密码已重置，请重新登录", null);
    }

    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(
            @Valid @RequestBody AuthDto.ChangePasswordRequest req) {
        authService.changePassword(SecurityUtils.currentUserId(), req);
        return ApiResponse.success("密码已更新，请重新登录", null);
    }
}
