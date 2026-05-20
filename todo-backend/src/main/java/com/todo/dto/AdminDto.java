package com.todo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class AdminDto {

    @Data
    public static class RoleUpdateRequest {
        private String role;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegistrationStatus {
        private boolean open;
        private boolean inviteRequired;
    }

    @Data
    public static class RegistrationUpdate {
        private Boolean open;
        private Boolean inviteRequired;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardSummary {
        private long totalUsers;
        private long enabledUsers;
        private long disabledUsers;
        private long totalTasks;
        private long todayActiveUsers;
    }

    @Data
    public static class BroadcastRequest {
        private String title;
        private String content;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BroadcastResult {
        private int sent;
    }
}
