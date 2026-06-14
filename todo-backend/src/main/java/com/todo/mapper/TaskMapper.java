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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    IPage<Task> selectPageWithAttachments(
            Page<Task> page,
            @Param("userId") Long userId,
            @Param("done") String done,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("keyword") String keyword,
            @Param("tagId") Long tagId
    );

    Task selectByIdWithAttachments(
            @Param("id") Long id,
            @Param("userId") Long userId
    );

    Task selectByIdIgnoreLogic(@Param("id") Long id);

    int restoreById(@Param("id") Long id, @Param("userId") Long userId);

    List<Task> selectTrashWithAttachments(@Param("userId") Long userId);

    List<Long> selectTrashIdsByUser(@Param("userId") Long userId);

    List<Long> selectExpiredTrashIds(@Param("cutoff") LocalDateTime cutoff);

    int hardDeleteByIds(@Param("ids") List<Long> ids);

    List<LocalDate> selectDistinctDates(@Param("userId") Long userId);

    TaskDto.DayStats selectDayStats(
            @Param("userId") Long userId,
            @Param("date") LocalDate date
    );

    TaskDto.DayStats selectTotalSportsStats(@Param("userId") Long userId);

    List<StatsDto.DailyTaskCount> selectDailyTaskCounts(
            @Param("userId") Long userId,
            @Param("since") LocalDate since
    );

    List<StatsDto.DailySports> selectDailySports(
            @Param("userId") Long userId,
            @Param("since") LocalDate since
    );

    StatsDto.CompletionSummary selectCompletionSummary(
            @Param("userId") Long userId,
            @Param("since") LocalDate since
    );

    StatsDto.Sports selectSportsSummary(
            @Param("userId") Long userId,
            @Param("since") LocalDate since
    );

    List<StatsDto.SportTypeSummary> selectSportsByType(
            @Param("userId") Long userId,
            @Param("since") LocalDate since
    );

    StatsDto.StreakResult selectStreaks(@Param("userId") Long userId);

    List<Map<String, Object>> selectUsersWithUndoneTasksToday();

    List<Task> selectDueReminderTasks(@Param("now") LocalDateTime now);

    int markReminderSent(@Param("id") Long id, @Param("now") LocalDateTime now);

    List<Task> selectByFullText(
            @Param("userId") Long userId,
            @Param("query") String query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    long countByFullText(
            @Param("userId") Long userId,
            @Param("query") String query
    );
}
