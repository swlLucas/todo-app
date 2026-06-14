package com.todo.mq;

import com.todo.config.RabbitMqConfig;
import com.todo.entity.AuditLog;
import com.todo.mapper.AuditLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuditLogConsumer {

    private final AuditLogMapper auditLogMapper;

    @RabbitListener(queues = RabbitMqConfig.QUEUE_AUDIT)
    public void consume(AuditLogMessage msg) {
        try {
            AuditLog entry = AuditLog.builder()
                    .userId(msg.getUserId())
                    .username(msg.getUsername())
                    .action(msg.getAction())
                    .targetType(msg.getTargetType())
                    .targetId(msg.getTargetId())
                    .detail(msg.getDetail())
                    .ip(msg.getIp())
                    .build();
            auditLogMapper.insert(entry);
        } catch (Exception e) {
            log.error("audit log insert failed: {}", msg, e);
            throw new AmqpRejectAndDontRequeueException("audit log insert failed", e);
        }
    }
}
