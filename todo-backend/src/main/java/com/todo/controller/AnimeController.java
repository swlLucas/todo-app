package com.todo.controller;

import com.todo.dto.AnimeDto;
import com.todo.dto.ApiResponse;
import com.todo.dto.TaskDto;
import com.todo.security.SecurityUtils;
import com.todo.service.AnimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/animes")
@RequiredArgsConstructor
public class AnimeController {

    private final AnimeService animeService;

    @GetMapping
    public ApiResponse<AnimeDto.GroupedByWeekday> list() {
        return ApiResponse.success(new AnimeDto.GroupedByWeekday(
                animeService.listGroupedByWeekday(SecurityUtils.currentUserId())));
    }

    @GetMapping("/completed")
    public ApiResponse<List<AnimeDto.AnimeResponse>> listCompleted() {
        return ApiResponse.success(animeService.listCompleted(SecurityUtils.currentUserId()));
    }

    @GetMapping("/search")
    public ApiResponse<List<AnimeDto.AnimeResponse>> search(
            @RequestParam(defaultValue = "") String keyword) {
        return ApiResponse.success(animeService.search(SecurityUtils.currentUserId(), keyword));
    }

    @GetMapping("/today")
    public ApiResponse<AnimeDto.AnimeResponse> todayAnime() {
        return ApiResponse.success(animeService.todayAnime(SecurityUtils.currentUserId()));
    }

    @GetMapping("/weekday/{weekday}")
    public ApiResponse<List<AnimeDto.AnimeResponse>> listByWeekday(@PathVariable Integer weekday) {
        return ApiResponse.success(animeService.listByWeekday(SecurityUtils.currentUserId(), weekday));
    }

    @PostMapping
    public ApiResponse<AnimeDto.AnimeResponse> create(@Valid @RequestBody AnimeDto.SaveRequest req) {
        return ApiResponse.success("添加成功", animeService.create(SecurityUtils.currentUserId(), req));
    }

    @PutMapping("/{id}")
    public ApiResponse<AnimeDto.AnimeResponse> update(
            @PathVariable Long id, @Valid @RequestBody AnimeDto.SaveRequest req) {
        return ApiResponse.success("修改成功", animeService.update(SecurityUtils.currentUserId(), id, req));
    }

    @PatchMapping("/{id}/progress")
    public ApiResponse<AnimeDto.AnimeResponse> updateProgress(
            @PathVariable Long id, @RequestBody AnimeDto.ProgressUpdateRequest req) {
        return ApiResponse.success(
                animeService.updateProgress(SecurityUtils.currentUserId(), id, req.getCurrentEp()));
    }

    @PostMapping("/{id}/watch-one")
    public ApiResponse<AnimeDto.WatchOneResponse> watchOne(@PathVariable Long id) {
        return ApiResponse.success("已记录", animeService.watchOne(SecurityUtils.currentUserId(), id));
    }

    @PostMapping("/{id}/add-task")
    public ApiResponse<TaskDto.TaskResponse> addAsTask(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate taskDate) {
        return ApiResponse.success("已加入待办",
                animeService.addAsTask(SecurityUtils.currentUserId(), id, taskDate));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        animeService.delete(SecurityUtils.currentUserId(), id);
        return ApiResponse.success("已删除", null);
    }
}
