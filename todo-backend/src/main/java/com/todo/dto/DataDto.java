package com.todo.dto;

import lombok.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DataDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExportTask {
        private String text;
        private Boolean done;
        private LocalDate taskDate;
        private Boolean isSports;
        private String sportType;
        private Integer calories;
        private Integer duration;
        @Valid
        @Size(max = 20)
        private List<ImageExport> images;
        @Valid
        @Size(max = 20)
        private List<LinkExport> links;
        @Size(max = 50)
        private List<String> tags;
        private LocalDateTime createdAt;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ImageExport {
        private String url;
        private String filename;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LinkExport {
        private String url;
        private String title;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JsonExport {
        private LocalDateTime exportedAt;
        private int version;
        @Valid
        @Size(max = 1000)
        private List<ExportTask> tasks;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImportResult {
        private int imported;
        private int tagsCreated;
    }
}
