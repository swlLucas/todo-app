package com.todo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sub_tasks")
public class SubTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private String text;

    @Builder.Default
    private Boolean done = false;

    @Builder.Default
    private Integer sortOrder = 0;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
