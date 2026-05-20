package com.todo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class AuthDto {

    @Data
    public static class RegisterRequest {
        @NotBlank
        @Size(min = 3, max = 50)
        private String username;

        @NotBlank
        @Email
        private String email;

        @NotBlank
        @Size(min = 6, max = 50)
        private String password;

        /** 邀请码（启用邀请码模式时必填） */
        private String inviteCode;
    }

    @Data
    public static class LoginRequest {
        @NotBlank
        private String username;   // 用户名 或 邮箱

        @NotBlank
        private String password;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TokenResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType = "Bearer";
        private long expiresIn;
        private UserInfo user;

        public TokenResponse(String accessToken, String refreshToken, long expiresIn, UserInfo user) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.expiresIn = expiresIn;
            this.user = user;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String username;
        private String email;
        private String avatarUrl;
        private String role;
        private Boolean enabled;

        public UserInfo(Long id, String username, String email, String avatarUrl, String role) {
            this.id = id; this.username = username; this.email = email;
            this.avatarUrl = avatarUrl; this.role = role; this.enabled = true;
        }
    }

    @Data
    public static class RefreshRequest {
        @NotBlank
        private String refreshToken;
    }

    @Data
    public static class ForgotPasswordRequest {
        @NotBlank
        @Email
        private String email;
    }

    @Data
    public static class ResetPasswordRequest {
        @NotBlank
        private String token;

        @NotBlank
        @Size(min = 6, max = 50)
        private String password;
    }

    @Data
    public static class ChangePasswordRequest {
        @NotBlank
        private String oldPassword;

        @NotBlank
        @Size(min = 6, max = 50)
        private String newPassword;
    }

    @Data
    public static class AvatarUpdateRequest {
        @NotBlank
        private String avatarUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ForgotPasswordResponse {
        private String message;
        private String resetUrl;   // 开发环境下返回完整重置链接，生产环境下通过邮件发送
    }
}
