package com.todo.dto;

import com.todo.entity.RandomPickItem;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public final class RandomPickDto {

    private RandomPickDto() {}

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SaveRequest {
        @NotBlank(message = "请输入番号列表")
        private String input;
    }

    public record PoolResponse(
            List<RandomPickItem> items,
            long total,
            long remaining
    ) {}

    public record PickResponse(
            RandomPickItem item,
            long remaining
    ) {}
}
