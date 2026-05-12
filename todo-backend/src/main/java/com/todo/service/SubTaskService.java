package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.todo.dto.SubTaskDto;
import com.todo.entity.SubTask;
import com.todo.entity.Task;
import com.todo.exception.NotFoundException;
import com.todo.mapper.SubTaskMapper;
import com.todo.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubTaskService {

    private final SubTaskMapper subTaskMapper;
    private final TaskMapper taskMapper;

    private Task findOwnedTask(Long userId, Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId) || task.getDeleted() == 1) {
            throw new NotFoundException("任务不存在");
        }
        return task;
    }

    private SubTask findOwned(Long userId, Long subTaskId) {
        SubTask st = subTaskMapper.selectById(subTaskId);
        if (st == null) throw new NotFoundException("子任务不存在");
        findOwnedTask(userId, st.getTaskId());
        return st;
    }

    public List<SubTaskDto.SubTaskResponse> listByTask(Long userId, Long taskId) {
        findOwnedTask(userId, taskId);
        return subTaskMapper.selectList(
                new LambdaQueryWrapper<SubTask>()
                        .eq(SubTask::getTaskId, taskId)
                        .orderByAsc(SubTask::getSortOrder)
                        .orderByAsc(SubTask::getId))
                .stream()
                .map(SubTaskDto.SubTaskResponse::from)
                .toList();
    }

    @Transactional
    public SubTaskDto.SubTaskResponse create(Long userId, Long taskId, SubTaskDto.CreateRequest req) {
        findOwnedTask(userId, taskId);

        long nextSort = subTaskMapper.selectCount(
                new LambdaQueryWrapper<SubTask>().eq(SubTask::getTaskId, taskId));

        SubTask st = SubTask.builder()
                .taskId(taskId)
                .text(req.getText())
                .done(false)
                .sortOrder((int) nextSort)
                .build();
        subTaskMapper.insert(st);
        return SubTaskDto.SubTaskResponse.from(st);
    }

    @Transactional
    public SubTaskDto.SubTaskResponse toggle(Long userId, Long id) {
        SubTask st = findOwned(userId, id);
        boolean newDone = !Boolean.TRUE.equals(st.getDone());
        subTaskMapper.update(null, new LambdaUpdateWrapper<SubTask>()
                .eq(SubTask::getId, id)
                .set(SubTask::getDone, newDone));
        st.setDone(newDone);
        return SubTaskDto.SubTaskResponse.from(st);
    }

    @Transactional
    public SubTaskDto.SubTaskResponse update(Long userId, Long id, SubTaskDto.UpdateRequest req) {
        findOwned(userId, id);
        subTaskMapper.update(null, new LambdaUpdateWrapper<SubTask>()
                .eq(SubTask::getId, id)
                .set(SubTask::getText, req.getText()));
        return SubTaskDto.SubTaskResponse.from(subTaskMapper.selectById(id));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        findOwned(userId, id);
        subTaskMapper.deleteById(id);
    }
}
