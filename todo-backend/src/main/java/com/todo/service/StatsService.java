package com.todo.service;

import com.todo.dto.StatsDto;
import com.todo.entity.User;
import com.todo.exception.NotFoundException;
import com.todo.mapper.AnimeMapper;
import com.todo.mapper.TaskMapper;
import com.todo.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final TaskMapper taskMapper;
    private final AnimeMapper animeMapper;
    private final UserMapper userMapper;

    public StatsDto.DashboardResponse dashboard(Long userId, String range) {
        LocalDate today = LocalDate.now();
        LocalDate registeredOn = registeredOn(userId);
        LocalDate since = resolveSince(range, today, registeredOn);

        // ── 范围聚合 ──
        StatsDto.CompletionSummary summary = taskMapper.selectCompletionSummary(userId, since);
        if (summary == null) summary = new StatsDto.CompletionSummary(0L, 0L);

        StatsDto.Sports sportsAgg = taskMapper.selectSportsSummary(userId, since);
        if (sportsAgg == null) sportsAgg = StatsDto.Sports.builder().build();
        sportsAgg.setDaily(taskMapper.selectDailySports(userId, since));
        sportsAgg.setByType(taskMapper.selectSportsByType(userId, since));

        // ── 热力图（始终从注册日起，generate_series 自动填充缺失日期） ──
        List<StatsDto.DailyTaskCount> allDaily = taskMapper.selectDailyTaskCounts(userId, registeredOn);
        List<StatsDto.HeatmapDay> heatmap = allDaily.stream()
                .map(d -> new StatsDto.HeatmapDay(d.getDate(), d.getDone()))
                .toList();

        // ── Streak（PostgreSQL 窗口函数，数据库层计算） ──
        StatsDto.StreakResult streaks = taskMapper.selectStreaks(userId);
        if (streaks == null) streaks = new StatsDto.StreakResult(0, 0);

        double rate = summary.getTotal() == 0 ? 0.0
                : Math.round(((double) summary.getDone() / summary.getTotal()) * 1000.0) / 1000.0;

        StatsDto.Completion completion = StatsDto.Completion.builder()
                .totalTasks(summary.getTotal())
                .doneTasks(summary.getDone())
                .completionRate(rate)
                .currentStreak(streaks.getCurrentStreak())
                .longestStreak(streaks.getLongestStreak())
                .heatmap(heatmap)
                .build();

        // ── 番剧 ──
        StatsDto.AnimeStats animeStats = buildAnimeStats(userId);

        return StatsDto.DashboardResponse.builder()
                .range(range)
                .sinceDate(since)
                .untilDate(today)
                .completion(completion)
                .sports(sportsAgg)
                .anime(animeStats)
                .build();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private LocalDate registeredOn(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new NotFoundException("用户不存在");
        return user.getCreatedAt() != null
                ? user.getCreatedAt().toLocalDate()
                : LocalDate.now();
    }

    private LocalDate resolveSince(String range, LocalDate today, LocalDate registeredOn) {
        if (range == null) return today.minusDays(29);
        return switch (range) {
            case "7d"  -> today.minusDays(6);
            case "30d" -> today.minusDays(29);
            case "90d" -> today.minusDays(89);
            case "all" -> registeredOn;
            default    -> today.minusDays(29);
        };
    }

    private StatsDto.AnimeStats buildAnimeStats(Long userId) {
        Map<String, Long> counts = new HashMap<>();
        for (StatsDto.AnimeStatusCount c : animeMapper.selectStatusCounts(userId)) {
            counts.put(c.getStatus(), c.getCount());
        }
        Long episodes = animeMapper.selectTotalEpisodesWatched(userId);
        return StatsDto.AnimeStats.builder()
                .watching(counts.getOrDefault("watching", 0L))
                .completed(counts.getOrDefault("completed", 0L))
                .dropped(counts.getOrDefault("dropped", 0L))
                .plan(counts.getOrDefault("plan", 0L))
                .totalEpisodesWatched(episodes != null ? episodes : 0L)
                .build();
    }
}
