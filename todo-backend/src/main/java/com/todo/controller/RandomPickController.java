package com.todo.controller;

import com.todo.dto.ApiResponse;
import com.todo.dto.RandomPickDto;
import com.todo.security.SecurityUtils;
import com.todo.service.RandomPickService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/random-picks")
@RequiredArgsConstructor
public class RandomPickController {

    private final RandomPickService randomPickService;

    @GetMapping
    public ApiResponse<RandomPickDto.PoolResponse> list() {
        return ApiResponse.success(randomPickService.list(SecurityUtils.currentUserId()));
    }

    @PostMapping
    public ApiResponse<RandomPickDto.PoolResponse> save(@Valid @RequestBody RandomPickDto.SaveRequest request) {
        return ApiResponse.success(randomPickService.save(SecurityUtils.currentUserId(), request.getInput()));
    }

    @PostMapping("/pick")
    public ApiResponse<RandomPickDto.PickResponse> pick() {
        return ApiResponse.success(randomPickService.pick(SecurityUtils.currentUserId()));
    }

    @PostMapping("/refresh")
    public ApiResponse<RandomPickDto.PoolResponse> refresh() {
        return ApiResponse.success(randomPickService.refresh(SecurityUtils.currentUserId()));
    }
}
