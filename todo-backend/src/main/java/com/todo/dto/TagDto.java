package com.todo.dto;

import com.todo.entity.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class TagDto {

    @Data
    public static class SaveRequest {
        @NotBlank
        @Size(max = 50)
        private String name;

        @NotBlank
        @Pattern(regexp = "gray|red|orange|yellow|green|blue|purple|pink",
                 message = "颜色只能是 gray/red/orange/yellow/green/blue/purple/pink 之一")
        private String color = "gray";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TagResponse {
        private Long id;
        private String name;
        private String color;

        public static TagResponse from(Tag t) {
            return new TagResponse(t.getId(), t.getName(), t.getColor());
        }
    }

    /** 批量 join 的中间结构 */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaskTagRow {
        private Long taskId;
        private Long tagId;
        private String tagName;
        private String tagColor;
    }
}
