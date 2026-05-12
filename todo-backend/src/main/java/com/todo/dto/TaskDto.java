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

        private LocalDate taskDate;  // 不传则默认今天

        private Long animeId;          // 关联番剧 ID（可选）

        private Boolean isSports = false;

        @jakarta.validation.constraints.Min(0)
        private Integer calories;      // 消耗卡路里（运动任务）

        @jakarta.validation.constraints.Min(0)
        private Integer duration;      // 运动时长（分钟）

        @Valid
        private List<ImageRef> images;

        @Valid
        private List<LinkRef> links;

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

        @jakarta.validation.constraints.Min(0)
        private Integer calories;

        @jakarta.validation.constraints.Min(0)
        private Integer duration;

        @Valid
        private List<ImageRef> images;

        @Valid
        private List<LinkRef> links;

        private List<Long> tagIds;     // null 表示不改，[] 表示清空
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
        private Integer calories;
        private Integer duration;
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
                    .calories(t.getCalories())
                    .duration(t.getDuration())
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

    /** 从 Todo 界面更新关联番剧的请求体 */
    @lombok.Data
    public static class LinkedAnimeUpdateRequest {
        @jakarta.validation.constraints.Min(0)
        private Integer currentEp;   // null 表示不修改

        @jakarta.validation.constraints.Size(max = 500)
        private String siteUrl;      // null 表示不修改
    }

    /** 任务卡片里展示的番剧摘要 */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    @lombok.Builder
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

    /** 当天统计：冰淇淋 + 卡路里 */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DayStats {
        private java.time.LocalDate date;
        private int totalIceCream;      // 所有已完成任务的冰淇淋总数
        private int totalCalories;      // 所有已完成运动任务的卡路里总数
        private int totalDuration;      // 所有已完成任务的总时长（分钟）
        private long completedCount;    // 已完成任务数
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class PageResult {
        private java.util.List<TaskResponse> items;
        private long total;
        private int page;
        private int size;
        private int totalPages;
    }

    /** 批量操作请求 */
    @Data
    public static class BulkActionRequest {
        @jakarta.validation.constraints.NotEmpty
        private List<Long> taskIds;

        /** complete | uncomplete | delete | change-date | add-tag | remove-tag */
        @jakarta.validation.constraints.NotBlank
        private String action;

        // 视 action 用：
        private LocalDate newDate;
        private Long tagId;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BulkActionResponse {
        private int affected;
    }

    /** 复制到日期 */
    @Data
    public static class CopyRequest {
        @jakarta.validation.constraints.NotNull
        private LocalDate taskDate;
    }

    // ══════════════════════════════════════════════════════
    //  全文搜索（v3.8）
    // ══════════════════════════════════════════════════════

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchResult {
        private List<TaskResponse> items;
        private long total;
        private String query;
        private double maxRank;   // 最高相关性评分
    }

    @Data
    public static class SearchRequest {
        @NotBlank
        @Size(max = 200)
        private String q;
    }

    /** 搜索请求（查询参数版） */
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

}