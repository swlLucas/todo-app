package com.todo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tasks")
public class Task {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String text;
    private Boolean done;

    // 任务归属日期，默认创建当天
    private LocalDate taskDate;

    // 关联的番剧 ID（可为空）
    private Long animeId;

    // 耗时（冰淇淋数量）
    private Integer iceCream;

    // 是否为运动任务
    @Builder.Default
    private Boolean isSports = false;

    // 消耗卡路里（运动任务专用）
    private Integer calories;

    // 运动时长（分钟，Sports 任务专用）
    private Integer duration;

    @TableLogic
    @Builder.Default
    private Integer deleted = 0;

    private LocalDateTime deletedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    // 关联字段，不映射到数据库
    @TableField(exist = false)
    @Builder.Default
    private List<TaskImage> images = new ArrayList<>();

    @TableField(exist = false)
    @Builder.Default
    private List<TaskLink> links = new ArrayList<>();

    // 全文搜索相关性评分（v3.8），仅 selectByFullText 时填充
    @TableField(exist = false)
    private Double rank;
}
