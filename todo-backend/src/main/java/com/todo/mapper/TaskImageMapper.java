package com.todo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.todo.entity.TaskImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TaskImageMapper extends BaseMapper<TaskImage> {

    @Select("""
            SELECT COUNT(*)
            FROM task_images i
            INNER JOIN tasks t ON t.id = i.task_id
            WHERE i.url = #{url}
              AND t.user_id = #{userId}
              AND t.deleted = 0
            """)
    int countOwnedActiveByUrl(@Param("url") String url, @Param("userId") Long userId);
}
