package com.todo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.todo.config.RabbitMqConfig;
import com.todo.entity.AuditLog;
import com.todo.mapper.AuditLogMapper;
import com.todo.mq.AuditLogMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogMapper auditLogMapper;
    private final RabbitTemplate rabbitTemplate;

    /** 发消息到 MQ，由 AuditLogConsumer 异步落库 */
    public void log(Long userId, String username, String action,
                    String targetType, Long targetId, String detail, String ip) {
        AuditLogMessage msg = new AuditLogMessage(userId, username, action, targetType, targetId, detail, ip);
        rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE, RabbitMqConfig.KEY_AUDIT, msg);
    }

    /** 分页查询日志（管理员） */
    public Page<AuditLog> listPage(String action, Long userId, int page, int size) {
        LambdaQueryWrapper<AuditLog> q = new LambdaQueryWrapper<AuditLog>()
                .orderByDesc(AuditLog::getCreatedAt);
        if (action != null && !action.isBlank()) q.eq(AuditLog::getAction, action);
        if (userId != null) q.eq(AuditLog::getUserId, userId);
        return auditLogMapper.selectPage(new Page<>(page, size), q);
    }
}
