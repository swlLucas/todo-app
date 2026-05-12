package com.todo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user_wechat_subscriptions")
public class UserWechatSubscription {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String templateId;

    @Builder.Default
    private Boolean subscribed = true;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
