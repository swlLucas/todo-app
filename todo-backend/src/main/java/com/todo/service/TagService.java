package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.todo.dto.TagDto;
import com.todo.entity.Tag;
import com.todo.exception.BusinessException;
import com.todo.exception.NotFoundException;
import com.todo.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagMapper tagMapper;

    public List<TagDto.TagResponse> listAll(Long userId) {
        return tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                        .eq(Tag::getUserId, userId)
                        .orderByAsc(Tag::getName))
                .stream().map(TagDto.TagResponse::from).toList();
    }

    @Transactional
    public TagDto.TagResponse create(Long userId, TagDto.SaveRequest req) {
        if (tagMapper.selectCount(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, userId)
                .eq(Tag::getName, req.getName())) > 0) {
            throw new BusinessException("标签 " + req.getName() + " 已存在");
        }
        Tag tag = Tag.builder()
                .userId(userId)
                .name(req.getName())
                .color(req.getColor() != null ? req.getColor() : "gray")
                .build();
        tagMapper.insert(tag);
        return TagDto.TagResponse.from(tag);
    }

    @Transactional
    public TagDto.TagResponse update(Long userId, Long id, TagDto.SaveRequest req) {
        Tag tag = findOwned(userId, id);
        if (!tag.getName().equals(req.getName())
                && tagMapper.selectCount(new LambdaQueryWrapper<Tag>()
                        .eq(Tag::getUserId, userId)
                        .eq(Tag::getName, req.getName())
                        .ne(Tag::getId, id)) > 0) {
            throw new BusinessException("标签 " + req.getName() + " 已存在");
        }
        tag.setName(req.getName());
        tag.setColor(req.getColor());
        tagMapper.updateById((Tag) tag);
        return TagDto.TagResponse.from(tag);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        findOwned(userId, id);
        tagMapper.deleteTaskTagsByTag(id);
        tagMapper.deleteById(id);
    }

    private Tag findOwned(Long userId, Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null || !tag.getUserId().equals(userId)) {
            throw new NotFoundException("标签不存在");
        }
        return tag;
    }
}
