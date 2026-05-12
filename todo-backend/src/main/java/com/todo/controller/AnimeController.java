package com.todo.controller;

import com.todo.dto.AnimeDto;
import com.todo.dto.ApiResponse;
import com.todo.dto.TaskDto;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.format.annotation.DateTimeFormat;
import com.todo.security.SecurityUtils;
import com.todo.service.AnimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/animes")
@RequiredArgsConstructor
public class AnimeController {

    private final AnimeService animeService;

    /** 按星期分组返回全部动漫 */
    @Hidden
    @GetMapping
    public ApiResponse<Map<Integer, List<AnimeDto.AnimeResponse>>> list() {
        return ApiResponse.success(
                animeService.listGroupedByWeekday(SecurityUtils.currentUserId())
        );
    }

    /** 查询已看完的番剧 */
    @GetMapping("/completed")
    public ApiResponse<List<AnimeDto.AnimeResponse>> listCompleted() {
        return ApiResponse.success(
                animeService.listCompleted(SecurityUtils.currentUserId())
        );
    }

    /** 根据名字模糊搜索 */
    @GetMapping("/search")
    public ApiResponse<List<AnimeDto.AnimeResponse>> search(
            @RequestParam(defaultValue = "") String keyword) {
        return ApiResponse.success(
                animeService.search(SecurityUtils.currentUserId(), keyword));
    }

    /** 当天播出的随机一条番剧（用于弹窗提醒） */
    @GetMapping("/today")
    public ApiResponse<AnimeDto.AnimeResponse> todayAnime() {
        return ApiResponse.success(
                animeService.todayAnime(SecurityUtils.currentUserId()));
    }

    /** 查询某星期的动漫 */
    @GetMapping("/weekday/{weekday}")
    public ApiResponse<List<AnimeDto.AnimeResponse>> listByWeekday(
            @PathVariable Integer weekday) {
        return ApiResponse.success(
                animeService.listByWeekday(SecurityUtils.currentUserId(), weekday)
        );
    }

    /** 新增 */
    @PostMapping
    public ApiResponse<AnimeDto.AnimeResponse> create(
            @Valid @RequestBody AnimeDto.SaveRequest req) {
        return ApiResponse.success("添加成功",
                animeService.create(SecurityUtils.currentUserId(), req));
    }

    /** 修改 */
    @PutMapping("/{id}")
    public ApiResponse<AnimeDto.AnimeResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AnimeDto.SaveRequest req) {
        return ApiResponse.success("修改成功",
                animeService.update(SecurityUtils.currentUserId(), id, req));
    }

    /** 快速更新进度 */
    @Hidden
    @PatchMapping("/{id}/progress")
    public ApiResponse<AnimeDto.AnimeResponse> updateProgress(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        return ApiResponse.success(
                animeService.updateProgress(SecurityUtils.currentUserId(), id, body.get("currentEp"))
        );
    }

    /**
     * 一键看完一话：currentEp +1，自动建关联任务，达到总集数自动归档
     * POST /animes/{id}/watch-one
     */
    @PostMapping("/{id}/watch-one")
    public ApiResponse<AnimeDto.WatchOneResponse> watchOne(@PathVariable Long id) {
        return ApiResponse.success("已记录",
                animeService.watchOne(SecurityUtils.currentUserId(), id));
    }

    /**
     * 一键将番剧加入 Todo 待办
     * POST /animes/{id}/add-task?taskDate=2026-04-27（日期可选，默认今天）
     */
    @PostMapping("/{id}/add-task")
    public ApiResponse<TaskDto.TaskResponse> addAsTask(
            @PathVariable Long id,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate taskDate) {
        return ApiResponse.success("已加入待办",
                animeService.addAsTask(SecurityUtils.currentUserId(), id, taskDate));
    }

    /** 逻辑删除 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        animeService.delete(SecurityUtils.currentUserId(), id);
        return ApiResponse.success("已删除", null);
    }
}
