package com.todo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.todo.dto.StatsDto;
import com.todo.dto.TaskDto;
import com.todo.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    // 分页查询（支持 filter + 日期范围 + 关键词 + 标签筛选）
    IPage<Task> selectPageWithAttachments(
            Page<Task> page,
            @Param("userId") Long userId,
            @Param("done")   String done,
            @Param("startDate") LocalDate startDate,
            @Param("endDate")   LocalDate endDate,
            @Param("keyword")   String keyword,
            @Param("tagId")     Long tagId
    );

    // 单条查询（含附件）
    Task selectByIdWithAttachments(
            @Param("id")     Long id,
            @Param("userId") Long userId
    );

    // 忽略逻辑删除，按 ID 查询（用于 restore 撤销删除）
    Task selectByIdIgnoreLogic(@Param("id") Long id);

    /** 恢复软删任务 */
    int restoreById(@Param("id") Long id, @Param("userId") Long userId);

    // 查询用户有任务的所有日期（用于前端日历/日期列表）
    List<LocalDate> selectDistinctDates(@Param("userId") Long userId);

    // SQL 聚合：指定日期的统计（冰淇淋 / 卡路里 / 耗时 / 完成数）
    TaskDto.DayStats selectDayStats(
            @Param("userId") Long userId,
            @Param("date")   LocalDate date
    );

    // SQL 聚合：全部已完成 Sports 任务统计
    TaskDto.DayStats selectTotalSportsStats(@Param("userId") Long userId);

    // ── 统计看板用 ─────────────────────────────────────────────────────────────

    /** 范围内每日 total/done 计数（since 为 null 时不限起始日） */
    List<StatsDto.DailyTaskCount> selectDailyTaskCounts(
            @Param("userId") Long userId,
            @Param("since")  LocalDate since
    );

    /** 范围内每日运动 minutes/calories（已完成 + is_sports） */
    List<StatsDto.DailySports> selectDailySports(
            @Param("userId") Long userId,
            @Param("since")  LocalDate since
    );

    /** 范围内 total + done 汇总 */
    StatsDto.CompletionSummary selectCompletionSummary(
            @Param("userId") Long userId,
            @Param("since")  LocalDate since
    );

    /** 范围内运动汇总（minutes/calories/activeDays） */
    StatsDto.Sports selectSportsSummary(
            @Param("userId") Long userId,
            @Param("since")  LocalDate since
    );

    /**
     * PostgreSQL 窗口函数计算 streak：
     * currentStreak = 截至今天（或昨天）的连续打卡天数
     * longestStreak = 历史最长连续打卡天数
     */
    StatsDto.StreakResult selectStreaks(@Param("userId") Long userId);

    /** 查询今日有未完成任务的所有用户及其数量（用于提醒调度） */
    List<Map<String, Object>> selectUsersWithUndoneTasksToday();

    // ══════════════════════════════════════════════════════
    //  全文搜索（v3.8）— 需先执行 upgrade-v3.8.sql
    // ══════════════════════════════════════════════════════

    /**
     * 全文搜索任务（tsvector @@ plainto_tsquery + ILIKE 混合）
     * 按 ts_rank 相关性降序，适用于英文/中文混合搜索
     */
    List<Task> selectByFullText(
            @Param("userId") Long userId,
            @Param("query")  String query
    );

    /** 全文搜索结果总数（分页用） */
    long countByFullText(
            @Param("userId") Long userId,
            @Param("query")  String query
    );
}
