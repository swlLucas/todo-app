package com.todo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("animes")
public class Anime {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String name;           // 动漫名称

    private String coverUrl;       // 封面图片 URL（OSS）

    private String siteUrl;        // 网页链接

    private Integer weekday;       // 星期：1=周一 ... 7=周日

    private Integer currentEp;     // 当前进度（第几话）

    private Integer totalEp;       // 总集数（null=未知）

    private String status;         // 状态：watching/completed/dropped/plan

    private String remark;         // 备注

    private Long bgmSubjectId;     // Bangumi subject ID（可选）

    @TableLogic
    @Builder.Default
    private Integer deleted = 0;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
