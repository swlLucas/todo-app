package com.todo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("task_templates")
public class TaskTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String name;   // 模板显示名称

    private String text;   // 任务文本

    @Builder.Default
    private Boolean isSports = false;

    private String sportType;

    private Integer calories;

    private Integer duration;

    /** daily / weekly / monthly */
    @Builder.Default
    private String recurrenceType = "daily";

    /** weekly 时用，逗号分隔的星期数，如 "1,3,5" */
    private String weekdays;

    /** monthly 时用，1-31 */
    private Integer dayOfMonth;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
