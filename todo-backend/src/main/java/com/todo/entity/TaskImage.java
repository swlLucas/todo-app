package com.todo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("task_images")
public class TaskImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;
    private String url;
    private String filename;
    private Long size;
    private Integer sortOrder;
}
