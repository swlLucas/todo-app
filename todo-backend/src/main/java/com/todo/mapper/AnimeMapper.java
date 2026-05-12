package com.todo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.todo.dto.StatsDto;
import com.todo.entity.Anime;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AnimeMapper extends BaseMapper<Anime> {

    /** 按 status 分组计数（仅未删除） */
    List<StatsDto.AnimeStatusCount> selectStatusCounts(@Param("userId") Long userId);

    /** 累计追番集数 SUM(current_ep) */
    Long selectTotalEpisodesWatched(@Param("userId") Long userId);
}
