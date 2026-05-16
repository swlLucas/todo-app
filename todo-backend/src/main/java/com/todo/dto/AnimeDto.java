package com.todo.dto;

import com.todo.entity.Anime;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

public class AnimeDto {

    @Data
    public static class SaveRequest {
        @NotBlank(message = "动漫名称不能为空")
        @Size(max = 100)
        private String name;

        @Size(max = 500)
        private String coverUrl;

        @Size(max = 500)
        private String siteUrl;

        @NotNull(message = "播出星期不能为空")
        @Min(1) @Max(7)
        private Integer weekday;

        @Min(0)
        private Integer currentEp = 0;

        @Min(0)
        private Integer totalEp;

        // watching / completed
        private String status = "watching";

        @Size(max = 200)
        private String remark;

        private Long bgmSubjectId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnimeResponse {
        private Long id;
        private String name;
        private String coverUrl;
        private String siteUrl;
        private Integer weekday;
        private Integer currentEp;
        private Integer totalEp;
        private String status;
        private String remark;
        private Long bgmSubjectId;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static AnimeResponse from(Anime a) {
            return AnimeResponse.builder()
                    .id(a.getId())
                    .name(a.getName())
                    .coverUrl(a.getCoverUrl())
                    .siteUrl(a.getSiteUrl())
                    .weekday(a.getWeekday())
                    .currentEp(a.getCurrentEp())
                    .totalEp(a.getTotalEp())
                    .status(a.getStatus())
                    .remark(a.getRemark())
                    .bgmSubjectId(a.getBgmSubjectId())
                    .createdAt(a.getCreatedAt())
                    .updatedAt(a.getUpdatedAt())
                    .build();
        }
    }

    /** B2 一键 +1 的响应：返回更新后的番剧 + 新建的任务 */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WatchOneResponse {
        private AnimeResponse anime;
        private TaskDto.TaskResponse task;
        private boolean autoArchived;   // 是否触发"看完归档"
    }

    @Data
    public static class ProgressUpdateRequest {
        @Min(0)
        private Integer currentEp;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class GroupedByWeekday {
        private java.util.Map<Integer, java.util.List<AnimeResponse>> groups;
    }

}
