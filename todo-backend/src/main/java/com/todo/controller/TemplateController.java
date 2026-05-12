package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.TemplateDto;
import com.todo.security.SecurityUtils;
import com.todo.service.TemplateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/templates")
@RequiredArgsConstructor
public class TemplateController {

    private final TemplateService templateService;

    @GetMapping
    public ApiResponse<List<TemplateDto.TemplateResponse>> list() {
        return ApiResponse.success(templateService.list(SecurityUtils.currentUserId()));
    }

    @PostMapping
    public ApiResponse<TemplateDto.TemplateResponse> create(
            @Valid @RequestBody TemplateDto.SaveRequest req) {
        return ApiResponse.success("已创建", templateService.create(SecurityUtils.currentUserId(), req));
    }

    @PutMapping("/{id}")
    public ApiResponse<TemplateDto.TemplateResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TemplateDto.SaveRequest req) {
        return ApiResponse.success("已更新", templateService.update(SecurityUtils.currentUserId(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        templateService.delete(SecurityUtils.currentUserId(), id);
        return ApiResponse.success("已删除", null);
    }

    /** 从单个模板生成任务（可指定日期，默认今天） */
    @PostMapping("/{id}/generate")
    public ApiResponse<TemplateDto.GenerateResult> generate(
            @PathVariable Long id,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate taskDate) {
        return ApiResponse.success(templateService.generateFromTemplate(SecurityUtils.currentUserId(), id, taskDate));
    }

    /** 一键生成今日任务（所有适用模板） */
    @PostMapping("/generate-today")
    public ApiResponse<TemplateDto.GenerateResult> generateToday() {
        return ApiResponse.success(templateService.generateToday(SecurityUtils.currentUserId()));
    }
}
