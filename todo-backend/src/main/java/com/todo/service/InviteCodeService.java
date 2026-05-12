package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.todo.dto.InviteCodeDto;
import com.todo.entity.InviteCode;
import com.todo.entity.User;
import com.todo.exception.BusinessException;
import com.todo.mapper.InviteCodeMapper;
import com.todo.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InviteCodeService {

    private final InviteCodeMapper inviteCodeMapper;
    private final UserMapper userMapper;
    private final SecureRandom secureRandom = new SecureRandom();

    /** 生成邀请码（管理员调用） */
    @Transactional
    public List<InviteCodeDto.CodeInfo> generate(Long adminId, InviteCodeDto.GenerateRequest req) {
        int count = Math.max(1, Math.min(req.getCount(), 20));
        List<InviteCodeDto.CodeInfo> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            byte[] bytes = new byte[12];
            secureRandom.nextBytes(bytes);
            String code = HexFormat.of().formatHex(bytes).toUpperCase();
            InviteCode ic = InviteCode.builder()
                    .code(code)
                    .createdBy(adminId)
                    .expiresAt(req.getExpiresAt())
                    .build();
            inviteCodeMapper.insert(ic);
            result.add(toInfo(ic, null, null, null, null));
        }
        return result;
    }

    /** 查询所有邀请码（管理员） */
    public List<InviteCodeDto.CodeInfo> listAll() {
        List<InviteCode> codes = inviteCodeMapper.selectList(
                new LambdaQueryWrapper<InviteCode>().orderByDesc(InviteCode::getCreatedAt));
        if (codes.isEmpty()) return List.of();

        // 批量查用户名
        List<Long> userIds = codes.stream()
                .flatMap(c -> {
                    List<Long> ids = new ArrayList<>();
                    if (c.getCreatedBy() != null) ids.add(c.getCreatedBy());
                    if (c.getUsedBy() != null) ids.add(c.getUsedBy());
                    return ids.stream();
                })
                .distinct().toList();

        Map<Long, String> nameMap = userIds.isEmpty() ? Map.of() :
                userMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(User::getId, User::getUsername));

        return codes.stream()
                .map(c -> toInfo(c,
                        nameMap.get(c.getCreatedBy()),
                        c.getUsedBy(), nameMap.get(c.getUsedBy()),
                        null))
                .collect(Collectors.toList());
    }

    /** 撤销邀请码（未使用时） */
    @Transactional
    public void revoke(Long codeId) {
        InviteCode ic = inviteCodeMapper.selectById(codeId);
        if (ic == null) throw new BusinessException("邀请码不存在");
        if (ic.getUsedBy() != null) throw new BusinessException("邀请码已被使用，无法撤销");
        inviteCodeMapper.deleteById(codeId);
    }

    /** 仅校验邀请码有效性（不消费），抛出异常表示无效 */
    public void validateOnly(String code) {
        InviteCode ic = inviteCodeMapper.selectOne(
                new LambdaQueryWrapper<InviteCode>().eq(InviteCode::getCode, code));
        if (ic == null) throw new BusinessException("邀请码无效");
        if (ic.getUsedBy() != null) throw new BusinessException("邀请码已被使用");
        if (ic.getExpiresAt() != null && ic.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("邀请码已过期");
        }
    }

    /** 注册时校验并消费邀请码 */
    @Transactional
    public void consume(String code, Long newUserId) {
        InviteCode ic = inviteCodeMapper.selectOne(
                new LambdaQueryWrapper<InviteCode>().eq(InviteCode::getCode, code));
        if (ic == null) throw new BusinessException("邀请码无效");
        if (ic.getUsedBy() != null) throw new BusinessException("邀请码已被使用");
        if (ic.getExpiresAt() != null && ic.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("邀请码已过期");
        }
        ic.setUsedBy(newUserId);
        ic.setUsedAt(LocalDateTime.now());
        inviteCodeMapper.updateById(ic);
    }

    private InviteCodeDto.CodeInfo toInfo(InviteCode ic, String creatorName,
                                           Long usedBy, String usedByName, Object ignored) {
        boolean expired = ic.getExpiresAt() != null && ic.getExpiresAt().isBefore(LocalDateTime.now());
        boolean used = ic.getUsedBy() != null;
        return new InviteCodeDto.CodeInfo(
                ic.getId(), ic.getCode(),
                ic.getCreatedBy(), creatorName,
                usedBy, usedByName,
                ic.getExpiresAt(), ic.getUsedAt(), ic.getCreatedAt(),
                expired, used);
    }
}
