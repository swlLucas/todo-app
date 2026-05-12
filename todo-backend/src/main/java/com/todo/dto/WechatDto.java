package com.todo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class WechatDto {

    @Data
    public static class LoginRequest {
        @NotBlank
        private String code;       // wx.login() 返回的临时 code

        private String nickname;   // 可选，wx.getUserProfile 获取
        private String avatarUrl;  // 可选
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginResponse {
        private AuthDto.TokenResponse token;
        private boolean isNewUser;    // 是否自动创建了新账号
        private boolean needsBind;    // 是否需要绑定已有账号（当前实现始终 false，预留）
    }

    @Data
    public static class BindRequest {
        @NotBlank
        private String code;       // wx.login() 返回的临时 code
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BindingStatus {
        private boolean bound;
        private String nickname;
        private String avatarUrl;
    }
}
