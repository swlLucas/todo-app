package com.todo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 公众号（Official Account / MP）专用 DTO。
 */
public class WechatMpDto {

    @Data
    public static class LoginRequest {
        @NotBlank
        private String code;       // 公众号网页授权返回的 code

        private String state;      // 前端透传的状态（如回调路由）
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginResponse {
        private AuthDto.TokenResponse token;
        private boolean newUser;
        private String nickname;
        private String avatarUrl;
    }

    @Data
    public static class SubscribeRequest {
        @NotBlank
        private String templateId;
    }
}
