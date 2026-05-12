package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.todo.dto.AnimeDto;
import com.todo.dto.TaskDto;
import com.todo.entity.Anime;
import com.todo.exception.NotFoundException;
import com.todo.mapper.AnimeMapper;
import com.todo.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnimeService {

    private final AnimeMapper animeMapper;
    private final TaskService  taskService;

    /** 查询全部，按星期分组返回 */
    public Map<Integer, List<AnimeDto.AnimeResponse>> listGroupedByWeekday(Long userId) {
        List<Anime> list = animeMapper.selectList(
                new LambdaQueryWrapper<Anime>()
                        .eq(Anime::getUserId, userId)
                        .eq(Anime::getDeleted, 0)
                        .ne(Anime::getStatus, "completed")  // 播出表不包含已看完
                        .isNotNull(Anime::getWeekday)       // 排除 weekday 为 null 的
                        .orderByAsc(Anime::getWeekday)
                        .orderByAsc(Anime::getCreatedAt)
        );
        return list.stream()
                .collect(Collectors.groupingBy(
                        Anime::getWeekday,
                        Collectors.mapping(AnimeDto.AnimeResponse::from, Collectors.toList())
                ));
    }

    /** 查询已看完的番剧（按更新时间倒序） */
    public List<AnimeDto.AnimeResponse> listCompleted(Long userId) {
        return animeMapper.selectList(
                new LambdaQueryWrapper<Anime>()
                        .eq(Anime::getUserId, userId)
                        .eq(Anime::getStatus, "completed")
                        .eq(Anime::getDeleted, 0)
                        .orderByDesc(Anime::getUpdatedAt)
        ).stream().map(AnimeDto.AnimeResponse::from).toList();
    }

    /** 根据名字模糊搜索 */
    public java.util.List<AnimeDto.AnimeResponse> search(Long userId, String keyword) {
        return animeMapper.selectList(
                new LambdaQueryWrapper<Anime>()
                        .eq(Anime::getUserId, userId)
                        .eq(Anime::getDeleted, 0)
                        .like(keyword != null && !keyword.isBlank(), Anime::getName, keyword.trim())
                        .orderByAsc(Anime::getWeekday)
                        .orderByAsc(Anime::getName)
        ).stream().map(AnimeDto.AnimeResponse::from).toList();
    }

    /** 当天播出的番剧（随机返回一条弹出提醒） */
    public AnimeDto.AnimeResponse todayAnime(Long userId) {
        int weekday = java.time.LocalDate.now().getDayOfWeek().getValue(); // 1=周一 7=周日
        java.util.List<Anime> list = animeMapper.selectList(
                new LambdaQueryWrapper<Anime>()
                        .eq(Anime::getUserId, userId)
                        .eq(Anime::getWeekday, weekday)
                        .eq(Anime::getStatus, "watching")
                        .eq(Anime::getDeleted, 0)
        );
        if (list.isEmpty()) return null;
        // 随机取一条
        java.util.Collections.shuffle(list);
        return AnimeDto.AnimeResponse.from(list.get(0));
    }

    /** 查询某星期的动漫 */
    public List<AnimeDto.AnimeResponse> listByWeekday(Long userId, Integer weekday) {
        return animeMapper.selectList(
                new LambdaQueryWrapper<Anime>()
                        .eq(Anime::getUserId, userId)
                        .eq(Anime::getWeekday, weekday)
                        .eq(Anime::getDeleted, 0)
                        .orderByAsc(Anime::getCreatedAt)
        ).stream().map(AnimeDto.AnimeResponse::from).toList();
    }

    /** 校验进度不超过总集数 */
    private void validateProgress(AnimeDto.SaveRequest req) {
        if (req.getCurrentEp() != null && req.getTotalEp() != null
                && req.getTotalEp() > 0 && req.getCurrentEp() > req.getTotalEp()) {
            throw new com.todo.exception.BusinessException(
                    "当前进度（" + req.getCurrentEp() + "话）不能超过总集数（" + req.getTotalEp() + "话）");
        }
    }

    /** 新增 */
    @Transactional
    public AnimeDto.AnimeResponse create(Long userId, AnimeDto.SaveRequest req) {
        validateProgress(req);
        Anime anime = Anime.builder()
                .userId(userId)
                .name(req.getName())
                .coverUrl(req.getCoverUrl())
                .siteUrl(req.getSiteUrl())
                .weekday(req.getWeekday())
                .currentEp(req.getCurrentEp() != null ? req.getCurrentEp() : 0)
                .totalEp(req.getTotalEp())
                .status(req.getStatus() != null ? req.getStatus() : "watching")
                .remark(req.getRemark())
                .bgmSubjectId(req.getBgmSubjectId())
                .deleted(0)
                .build();
        animeMapper.insert(anime);
        return AnimeDto.AnimeResponse.from(anime);
    }

    /** 修改 */
    @Transactional
    public AnimeDto.AnimeResponse update(Long userId, Long id, AnimeDto.SaveRequest req) {
        validateProgress(req);
        Anime anime = findOwned(userId, id);
        anime.setName(req.getName());
        anime.setCoverUrl(req.getCoverUrl());
        anime.setSiteUrl(req.getSiteUrl());
        anime.setWeekday(req.getWeekday());
        anime.setCurrentEp(req.getCurrentEp() != null ? req.getCurrentEp() : 0);
        anime.setTotalEp(req.getTotalEp());
        anime.setStatus(req.getStatus() != null ? req.getStatus() : "watching");
        anime.setRemark(req.getRemark());
        anime.setBgmSubjectId(req.getBgmSubjectId());
        animeMapper.updateById(anime);
        return AnimeDto.AnimeResponse.from(anime);
    }

    /** 快速更新进度（B3：达到总集数自动归档为 completed） */
    @Transactional
    public AnimeDto.AnimeResponse updateProgress(Long userId, Long id, Integer currentEp) {
        Anime anime = findOwned(userId, id);
        if (currentEp != null && anime.getTotalEp() != null
                && anime.getTotalEp() > 0 && currentEp > anime.getTotalEp()) {
            throw new com.todo.exception.BusinessException(
                    "进度不能超过总集数（" + anime.getTotalEp() + "话）");
        }
        LambdaUpdateWrapper<Anime> wrapper = new LambdaUpdateWrapper<Anime>()
                .eq(Anime::getId, id)
                .eq(Anime::getUserId, userId)
                .set(Anime::getCurrentEp, currentEp);
        if (shouldAutoArchive(currentEp, anime.getTotalEp(), anime.getStatus())) {
            wrapper.set(Anime::getStatus, "completed");
        }
        animeMapper.update(null, wrapper);
        return AnimeDto.AnimeResponse.from(findOwned(userId, id));
    }

    /**
     * B2：一键看完一话
     *  - currentEp += 1
     *  - 自动创建一条今日已完成任务"看了《XX》第 N 话"，关联 anime_id
     *  - 若到达总集数则状态归档为 completed（B3）
     */
    @Transactional
    public AnimeDto.WatchOneResponse watchOne(Long userId, Long animeId) {
        Anime anime = findOwned(userId, animeId);
        int next = (anime.getCurrentEp() == null ? 0 : anime.getCurrentEp()) + 1;
        if (anime.getTotalEp() != null && anime.getTotalEp() > 0 && next > anime.getTotalEp()) {
            throw new com.todo.exception.BusinessException(
                    "已经追完了，进度不能超过总集数（" + anime.getTotalEp() + "话）");
        }

        boolean autoArchive = shouldAutoArchive(next, anime.getTotalEp(), anime.getStatus());

        LambdaUpdateWrapper<Anime> wrapper = new LambdaUpdateWrapper<Anime>()
                .eq(Anime::getId, animeId)
                .eq(Anime::getUserId, userId)
                .set(Anime::getCurrentEp, next);
        if (autoArchive) wrapper.set(Anime::getStatus, "completed");
        animeMapper.update(null, wrapper);

        // 创建关联任务（已完成 + 今日 + 关联番剧）
        TaskDto.CreateRequest taskReq = new TaskDto.CreateRequest();
        taskReq.setText("看了《" + anime.getName() + "》第 " + next + " 话");
        taskReq.setTaskDate(java.time.LocalDate.now());
        taskReq.setAnimeId(animeId);
        taskReq.setDone(true);
        TaskDto.TaskResponse task = taskService.create(userId, taskReq);

        Anime updated = findOwned(userId, animeId);
        return new AnimeDto.WatchOneResponse(
                AnimeDto.AnimeResponse.from(updated), task, autoArchive);
    }

    /** 是否触发"看完一话"自动归档 */
    private boolean shouldAutoArchive(Integer currentEp, Integer totalEp, String currentStatus) {
        return currentEp != null
                && totalEp != null && totalEp > 0
                && currentEp >= totalEp
                && !"completed".equals(currentStatus);
    }

    /**
     * 将番剧作为任务添加到 Todo
     * text 格式：「看 {番剧名} 第 {下一话} 话」
     */
    @org.springframework.transaction.annotation.Transactional
    public TaskDto.TaskResponse addAsTask(Long userId, Long animeId, java.time.LocalDate taskDate) {
        Anime anime = findOwned(userId, animeId);
        int nextEp = anime.getCurrentEp() + 1;
        String text = "看《" + anime.getName() + "》第 " + nextEp + " 话";

        TaskDto.CreateRequest req = new TaskDto.CreateRequest();
        req.setText(text);
        req.setTaskDate(taskDate != null ? taskDate : java.time.LocalDate.now());
        req.setAnimeId(animeId);
        return taskService.create(userId, req);
    }

    /** 逻辑删除 */
    @Transactional
    public void delete(Long userId, Long id) {
        findOwned(userId, id);
        animeMapper.update(null, new LambdaUpdateWrapper<Anime>()
                .eq(Anime::getId, id)
                .eq(Anime::getUserId, userId)
                .set(Anime::getDeleted, 1));
    }

    private Anime findOwned(Long userId, Long id) {
        Anime anime = animeMapper.selectOne(new LambdaQueryWrapper<Anime>()
                .eq(Anime::getId, id)
                .eq(Anime::getUserId, userId)
                .eq(Anime::getDeleted, 0));
        if (anime == null) throw new NotFoundException("动漫不存在");
        return anime;
    }
}
