package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.todo.dto.RandomPickDto;
import com.todo.entity.RandomPickItem;
import com.todo.exception.BusinessException;
import com.todo.mapper.RandomPickItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class RandomPickService {

    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z]+-[0-9]+$");
    private final RandomPickItemMapper randomPickItemMapper;
    private final SecureRandom random = new SecureRandom();

    public RandomPickDto.PoolResponse list(Long userId) {
        List<RandomPickItem> items = randomPickItemMapper.selectList(baseQuery(userId));
        long remaining = items.stream().filter(item -> !Boolean.TRUE.equals(item.getPicked())).count();
        return new RandomPickDto.PoolResponse(items, items.size(), remaining);
    }

    @Transactional
    public RandomPickDto.PoolResponse save(Long userId, String input) {
        Set<String> codes = parse(input);
        if (codes.isEmpty()) {
            throw new BusinessException("请输入至少一个有效番号");
        }

        randomPickItemMapper.delete(new LambdaQueryWrapper<RandomPickItem>()
                .eq(RandomPickItem::getUserId, userId));
        for (String code : codes) {
            randomPickItemMapper.insert(RandomPickItem.builder()
                    .userId(userId)
                    .code(code)
                    .picked(false)
                    .build());
        }
        return list(userId);
    }

    @Transactional
    public RandomPickDto.PickResponse pick(Long userId) {
        List<RandomPickItem> candidates = randomPickItemMapper.selectList(
                new LambdaQueryWrapper<RandomPickItem>()
                        .eq(RandomPickItem::getUserId, userId)
                        .eq(RandomPickItem::getPicked, false)
                        .orderByAsc(RandomPickItem::getId)
        );
        if (candidates.isEmpty()) {
            throw new BusinessException("随机池为空或已抽完，请刷新随机池子");
        }

        RandomPickItem selected = candidates.get(random.nextInt(candidates.size()));
        selected.setPicked(true);
        randomPickItemMapper.updateById(selected);
        return new RandomPickDto.PickResponse(selected, candidates.size() - 1L);
    }

    @Transactional
    public RandomPickDto.PoolResponse refresh(Long userId) {
        randomPickItemMapper.update(null,
                new LambdaUpdateWrapper<RandomPickItem>()
                        .eq(RandomPickItem::getUserId, userId)
                        .eq(RandomPickItem::getPicked, true)
                        .set(RandomPickItem::getPicked, false));
        return list(userId);
    }

    private Set<String> parse(String input) {
        String normalized = input == null ? "" : input.toUpperCase(Locale.ROOT);
        String[] parts = normalized.split("[、,，\\s]+");
        Set<String> codes = new LinkedHashSet<>();
        for (String raw : parts) {
            String code = raw.trim();
            if (code.isEmpty()) {
                continue;
            }
            if (!CODE_PATTERN.matcher(code).matches()) {
                throw new BusinessException("无效番号格式: " + code);
            }
            codes.add(code);
        }
        return codes;
    }

    private LambdaQueryWrapper<RandomPickItem> baseQuery(Long userId) {
        return new LambdaQueryWrapper<RandomPickItem>()
                .eq(RandomPickItem::getUserId, userId)
                .orderByAsc(RandomPickItem::getPicked)
                .orderByAsc(RandomPickItem::getId);
    }
}
