package com.todo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.todo.entity.TaskTemplate;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskTemplateMapper extends BaseMapper<TaskTemplate> {
}
