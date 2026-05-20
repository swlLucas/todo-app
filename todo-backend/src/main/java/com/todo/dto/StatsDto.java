package com.todo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

public class StatsDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardResponse {
        private String range;          // "7d" | "30d" | "90d" | "all"
        private LocalDate sinceDate;   // 范围起始日期
        private LocalDate untilDate;   // 范围结束日期 (=今天)
        private Completion completion;
        private Sports sports;
        private AnimeStats anime;
    }

    // ── Completion ────────────────────────────────────────────────────────────

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Completion {
        private long totalTasks;          // 范围内任务总数
        private long doneTasks;           // 范围内已完成
        private double completionRate;    // doneTasks / totalTasks
        private int currentStreak;        // 当前连续打卡天数（截至今天）
        private int longestStreak;        // 历史最长（从注册日起）
        private List<HeatmapDay> heatmap; // 注册日 → 今天，每天的 done 数
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HeatmapDay {
        private LocalDate date;
        private long count;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DailyTaskCount {
        private LocalDate date;
        private long total;
        private long done;
    }

    // ── Sports ────────────────────────────────────────────────────────────────

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Sports {
        private long totalMinutes;
        private long totalCalories;
        private long activeDays;            // 范围内有运动的天数
        private List<DailySports> daily;    // 范围内每日数据
        private List<SportTypeSummary> byType;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DailySports {
        private LocalDate date;
        private long minutes;
        private long calories;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SportTypeSummary {
        private String sportType;
        private long totalMinutes;
        private long totalCalories;
        private long taskCount;
    }

    // ── Anime ─────────────────────────────────────────────────────────────────

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnimeStats {
        private long watching;
        private long completed;
        private long dropped;
        private long plan;
        private long totalEpisodesWatched;
    }

    // ── 范围内汇总（mapper 内部用） ────────────────────────────────────────────

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CompletionSummary {
        private long total;
        private long done;
    }

    // ── Streak（PostgreSQL 窗口函数计算结果） ─────────────────────────────────

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StreakResult {
        private int currentStreak;
        private int longestStreak;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AnimeStatusCount {
        private String status;
        private long count;
    }
}
