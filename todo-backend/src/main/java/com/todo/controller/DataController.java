package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.DataDto;
import com.todo.security.SecurityUtils;
import com.todo.service.DataService;
import com.todo.service.RateLimitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/data")
@RequiredArgsConstructor
public class DataController {

    private final DataService dataService;
    private final RateLimitService rateLimitService;

    @GetMapping("/export/json")
    public ApiResponse<DataDto.JsonExport> exportJson() {
        return ApiResponse.success(dataService.exportJson(SecurityUtils.currentUserId()));
    }

    @PostMapping("/import/json")
    public ApiResponse<DataDto.ImportResult> importJson(@Valid @RequestBody DataDto.JsonExport data) {
        Long userId = SecurityUtils.currentUserId();
        rateLimitService.checkImport(userId);
        return ApiResponse.success("Import completed", dataService.importJson(userId, data));
    }
}
