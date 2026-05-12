package com.todo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class InviteCodeDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CodeInfo {
        private Long id;
        private String code;
        private Long createdBy;
        private String createdByUsername;
        private Long usedBy;
        private String usedByUsername;
        private LocalDateTime expiresAt;
        private LocalDateTime usedAt;
        private LocalDateTime createdAt;
        private boolean expired;
        private boolean used;
    }

    @Data
    public static class GenerateRequest {
        /** 生成数量，默认1，最多20 */
        private int count = 1;
        /** 过期时间，null = 永不过期 */
        private LocalDateTime expiresAt;
    }
}
