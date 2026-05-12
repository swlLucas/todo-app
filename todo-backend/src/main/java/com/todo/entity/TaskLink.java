package com.todo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("task_links")
public class TaskLink {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;
    private String url;
    private String title;
    private Integer sortOrder;
}
