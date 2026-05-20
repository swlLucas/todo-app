package com.todo.dto;

import com.todo.entity.TaskTemplate;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class TemplateDto {

    @Data
    public static class SaveRequest {
        @NotBlank
        @Size(max = 100)
        private String name;

        @NotBlank
        @Size(max = 500)
        private String text;

        private Boolean isSports = false;

        @Size(max = 30)
        private String sportType;

        @Min(0)
        private Integer calories;

        @Min(0)
        private Integer duration;

        /** daily / weekly / monthly */
        @NotBlank
        @Pattern(regexp = "daily|weekly|monthly")
        private String recurrenceType = "daily";

        /** weekly 时传，如 [1,3,5]（1=周一…7=周日） */
        private List<Integer> weekdays;

        /** monthly 时传，1-31 */
        @Min(1) @Max(31)
        private Integer dayOfMonth;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TemplateResponse {
        private Long id;
        private String name;
        private String text;
        private Boolean isSports;
        private String sportType;
        private Integer calories;
        private Integer duration;
        private String recurrenceType;
        private List<Integer> weekdays;
        private Integer dayOfMonth;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static TemplateResponse from(TaskTemplate t) {
            List<Integer> wds = null;
            if (t.getWeekdays() != null && !t.getWeekdays().isBlank()) {
                wds = java.util.Arrays.stream(t.getWeekdays().split(","))
                        .map(String::trim).filter(s -> !s.isEmpty())
                        .map(Integer::parseInt).toList();
            }
            return TemplateResponse.builder()
                    .id(t.getId())
                    .name(t.getName())
                    .text(t.getText())
                    .isSports(Boolean.TRUE.equals(t.getIsSports()))
                    .sportType(t.getSportType())
                    .calories(t.getCalories())
                    .duration(t.getDuration())
                    .recurrenceType(t.getRecurrenceType())
                    .weekdays(wds)
                    .dayOfMonth(t.getDayOfMonth())
                    .createdAt(t.getCreatedAt())
                    .updatedAt(t.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class GenerateResult {
        private int generated;
        private List<TaskDto.TaskResponse> tasks;
    }
}
