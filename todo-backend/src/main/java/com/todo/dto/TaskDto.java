package com.todo.dto;

import com.todo.entity.Task;
import com.todo.entity.TaskImage;
import com.todo.entity.TaskLink;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class TaskDto {

    @Data
    public static class CreateRequest {
        @NotBlank
        @Size(max = 500)
        private String text;

        private Boolean done = false;
        private LocalDate taskDate;
        private Long animeId;
        private Boolean isSports = false;
        @Size(max = 30)
        private String sportType;
        private String priority;

        @jakarta.validation.constraints.Min(0)
        private Integer calories;

        @jakarta.validation.constraints.Min(0)
        private Integer duration;

        private LocalDateTime remindAt;
        private Boolean reminderEnabled = false;

        @Valid
        @Size(max = 20)
        private List<ImageRef> images;

        @Valid
        @Size(max = 20)
        private List<LinkRef> links;

        @Size(max = 50)
        private List<Long> tagIds;
    }

    @Data
    public static class UpdateRequest {
        @Size(max = 500)
        private String text;

        private Boolean done;
        private LocalDate taskDate;
        private Long animeId;
        private Boolean isSports;
        @Size(max = 30)
        private String sportType;
        private String priority;

        @jakarta.validation.constraints.Min(0)
        private Integer calories;

        @jakarta.validation.constraints.Min(0)
        private Integer duration;

        private LocalDateTime remindAt;
        private Boolean reminderEnabled;

        @Valid
        @Size(max = 20)
        private List<ImageRef> images;

        @Valid
        @Size(max = 20)
        private List<LinkRef> links;

        @Size(max = 50)
        private List<Long> tagIds;
    }

    @Data
    public static class ImageRef {
        @NotBlank
        @Size(max = 500)
        private String url;

        @Size(max = 200)
        private String filename;

        private Long size;
    }

    @Data
    public static class LinkRef {
        @NotBlank
        @URL
        @Size(max = 500)
        private String url;

        @Size(max = 200)
        private String title;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaskResponse {
        private Long id;
        private String text;
        private Boolean done;
        private LocalDate taskDate;
        private Long animeId;
        private AnimeInfo anime;
        private Integer iceCream;
        private Boolean isSports;
        private String sportType;
        private Integer calories;
        private Integer duration;
        private String priority;
        private Integer sortOrder;
        private LocalDateTime remindAt;
        private LocalDateTime remindedAt;
        private Boolean reminderEnabled;
        private List<ImageItem> images;
        private List<LinkItem> links;
        private List<TagDto.TagResponse> tags;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static TaskResponse from(Task t) {
            return TaskResponse.builder()
                    .id(t.getId())
                    .text(t.getText())
                    .done(t.getDone())
                    .taskDate(t.getTaskDate())
                    .animeId(t.getAnimeId())
                    .iceCream(t.getIceCream())
                    .isSports(Boolean.TRUE.equals(t.getIsSports()))
                    .sportType(t.getSportType())
                    .calories(t.getCalories())
                    .duration(t.getDuration())
                    .priority(t.getPriority())
                    .sortOrder(t.getSortOrder())
                    .remindAt(t.getRemindAt())
                    .remindedAt(t.getRemindedAt())
                    .reminderEnabled(Boolean.TRUE.equals(t.getReminderEnabled()))
                    .images(t.getImages().stream()
                            .sorted(Comparator.comparingInt(i -> i.getSortOrder() == null ? 0 : i.getSortOrder()))
                            .map(i -> new ImageItem(i.getId(), i.getUrl(), i.getFilename(), i.getSize()))
                            .toList())
                    .links(t.getLinks().stream()
                            .sorted(Comparator.comparingInt(l -> l.getSortOrder() == null ? 0 : l.getSortOrder()))
                            .map(l -> new LinkItem(l.getId(), l.getUrl(), l.getTitle()))
                            .toList())
                    .createdAt(t.getCreatedAt())
                    .updatedAt(t.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @AllArgsConstructor
    public static class ImageItem {
        private Long id;
        private String url;
        private String filename;
        private Long size;
    }

    @Data
    @AllArgsConstructor
    public static class LinkItem {
        private Long id;
        private String url;
        private String title;
    }

    @Data
    public static class LinkedAnimeUpdateRequest {
        @jakarta.validation.constraints.Min(0)
        private Integer currentEp;

        @jakarta.validation.constraints.Size(max = 500)
        private String siteUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AnimeInfo {
        private Long id;
        private String name;
        private String coverUrl;
        private String siteUrl;
        private Integer weekday;
        private Integer currentEp;
        private Integer totalEp;
        private String status;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DayStats {
        private LocalDate date;
        private int totalIceCream;
        private int totalCalories;
        private int totalDuration;
        private long completedCount;
    }

    @Data
    @AllArgsConstructor
    public static class PageResult {
        private List<TaskResponse> items;
        private long total;
        private int page;
        private int size;
        private int totalPages;
    }

    @Data
    public static class BulkActionRequest {
        @jakarta.validation.constraints.NotEmpty
        @Size(max = 200)
        private List<Long> taskIds;

        @jakarta.validation.constraints.NotBlank
        private String action;

        private LocalDate newDate;
        private Long tagId;
    }

    @Data
    public static class ReorderRequest {
        @jakarta.validation.constraints.NotEmpty
        @Size(max = 500)
        private List<Long> taskIds;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BulkActionResponse {
        private int affected;
    }

    @Data
    public static class CopyRequest {
        @jakarta.validation.constraints.NotNull
        private LocalDate taskDate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchResult {
        private List<TaskResponse> items;
        private long total;
        private String query;
        private double maxRank;
    }

    @Data
    public static class SearchRequest {
        @NotBlank
        @Size(max = 200)
        private String q;
    }

    @Data
    public static class SearchQuery {
        @NotBlank
        @Size(max = 200)
        private String q;

        @jakarta.validation.constraints.Min(0)
        private int page;

        @jakarta.validation.constraints.Min(1)
        @jakarta.validation.constraints.Max(100)
        private int size = 20;
    }

    public record TaskStats(long total, long active, long done) {}

    @Data
    @AllArgsConstructor
    public static class ClearCompletedResponse {
        private int deleted;
    }
}
