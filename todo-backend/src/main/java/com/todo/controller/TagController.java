package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.TagDto;
import com.todo.security.SecurityUtils;
import com.todo.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public ApiResponse<List<TagDto.TagResponse>> list() {
        return ApiResponse.success(tagService.listAll(SecurityUtils.currentUserId()));
    }

    @PostMapping
    public ApiResponse<TagDto.TagResponse> create(@Valid @RequestBody TagDto.SaveRequest req) {
        return ApiResponse.success("已创建", tagService.create(SecurityUtils.currentUserId(), req));
    }

    @PutMapping("/{id}")
    public ApiResponse<TagDto.TagResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody TagDto.SaveRequest req) {
        return ApiResponse.success("已保存", tagService.update(SecurityUtils.currentUserId(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        tagService.delete(SecurityUtils.currentUserId(), id);
        return ApiResponse.success("已删除", null);
    }
}
