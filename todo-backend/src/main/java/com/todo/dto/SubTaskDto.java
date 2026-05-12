package com.todo.dto;

import com.todo.entity.SubTask;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class SubTaskDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubTaskResponse {
        private Long id;
        private Long taskId;
        private String text;
        private Boolean done;
        private Integer sortOrder;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static SubTaskResponse from(SubTask st) {
            return SubTaskResponse.builder()
                    .id(st.getId())
                    .taskId(st.getTaskId())
                    .text(st.getText())
                    .done(Boolean.TRUE.equals(st.getDone()))
                    .sortOrder(st.getSortOrder())
                    .createdAt(st.getCreatedAt())
                    .updatedAt(st.getUpdatedAt())
                    .build();
        }
    }

    @Data
    public static class CreateRequest {
        @NotBlank
        @Size(max = 300)
        private String text;
    }

    @Data
    public static class UpdateRequest {
        @NotBlank
        @Size(max = 300)
        private String text;
    }
}
