package com.todo.dto;

import lombok.*;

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
        private List<ImageExport> images;
        private List<LinkExport> links;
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
