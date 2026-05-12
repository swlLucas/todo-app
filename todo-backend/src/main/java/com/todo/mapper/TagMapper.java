package com.todo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.todo.dto.TagDto;
import com.todo.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {

    /** 批量查询：给定 task_id 列表，返回每个 task 的 tag 列表（含 tag 详情） */
    List<TagDto.TaskTagRow> selectTagsForTasks(@Param("taskIds") List<Long> taskIds);

    /** 单 task 的 tag id 列表 */
    List<Long> selectTagIdsByTask(@Param("taskId") Long taskId);

    /** 批量插入 task-tag 关联 */
    int insertTaskTags(@Param("taskId") Long taskId, @Param("tagIds") List<Long> tagIds);

    /** 删除 task 的所有 tag 关联 */
    int deleteTaskTagsByTask(@Param("taskId") Long taskId);

    /** 删除 tag 时清理关联 */
    int deleteTaskTagsByTag(@Param("tagId") Long tagId);

    /** 删除单条 task-tag 关联 */
    int deleteTaskTagPair(@Param("taskId") Long taskId, @Param("tagId") Long tagId);
}
