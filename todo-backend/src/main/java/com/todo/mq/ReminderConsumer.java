package com.todo.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.config.RabbitMqConfig;
import com.todo.entity.Notification;
import com.todo.mapper.TaskMapper;
import com.todo.service.NotificationService;
import com.todo.service.SseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderConsumer {

    private final NotificationService notificationService;
    private final SseService sseService;
    private final ObjectMapper objectMapper;
    private final TaskMapper taskMapper;

    @RabbitListener(queues = RabbitMqConfig.QUEUE_REMINDER)
    public void consume(ReminderMessage msg) {
        try {
            boolean taskReminder = ReminderMessage.MODE_TASK.equals(msg.getMode());
            String title = taskReminder ? "任务提醒" : "今日任务提醒";
            String content = taskReminder
                    ? "该处理任务了：" + safeTaskText(msg)
                    : String.format("你今天还有 %d 个任务未完成，加油！", msg.getUndoneCount());

            Notification n = notificationService.save(
                    msg.getUserId(), "TASK_REMINDER", title, content, msg.getTaskId());

            String payload = objectMapper.writeValueAsString(n);
            sseService.push(msg.getUserId(), "notification", payload);

            if (taskReminder && msg.getTaskId() != null) {
                taskMapper.markReminderSent(msg.getTaskId(), LocalDateTime.now());
            }
        } catch (Exception e) {
            log.error("reminder consume failed: {}", msg, e);
            throw new AmqpRejectAndDontRequeueException("reminder consume failed", e);
        }
    }

    private String safeTaskText(ReminderMessage msg) {
        return msg.getTaskText() == null || msg.getTaskText().isBlank() ? "待办任务" : msg.getTaskText();
    }
}
