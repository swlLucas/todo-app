package com.todo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("notifications")
public class Notification {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String type;
    private String title;
    private String content;
    private Long taskId;

    @TableField("is_read")
    @Builder.Default
    private Boolean isRead = false;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
