package com.todo.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private LocalDate taskDate;
    private Long animeId;
    private Integer iceCream;

    @Builder.Default
    private Boolean isSports = false;

    private Integer calories;
    private Integer duration;
    private String sportType;
    private String priority;
    private Integer sortOrder;
    private LocalDateTime remindAt;
    private LocalDateTime remindedAt;

    @Builder.Default
    private Boolean reminderEnabled = false;

    @TableLogic
    @Builder.Default
    private Integer deleted = 0;

    private LocalDateTime deletedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    @Builder.Default
    private List<TaskImage> images = new ArrayList<>();

    @TableField(exist = false)
    @Builder.Default
    private List<TaskLink> links = new ArrayList<>();

    @TableField(exist = false)
    private Double rank;
}
