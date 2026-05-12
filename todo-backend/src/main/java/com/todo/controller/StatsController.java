package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.StatsDto;
import com.todo.security.SecurityUtils;
import com.todo.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    /** 看板：GET /stats/dashboard?range=7d|30d|90d|all */
    @GetMapping("/dashboard")
    public ApiResponse<StatsDto.DashboardResponse> dashboard(
            @RequestParam(defaultValue = "30d") String range) {
        return ApiResponse.success(statsService.dashboard(SecurityUtils.currentUserId(), range));
    }
}
