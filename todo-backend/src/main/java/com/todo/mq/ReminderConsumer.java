package com.todo.mq;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.config.RabbitMqConfig;
import com.todo.entity.Notification;
import com.todo.entity.UserWechatBinding;
import com.todo.entity.UserWechatSubscription;
import com.todo.mapper.TaskMapper;
import com.todo.mapper.UserWechatBindingMapper;
import com.todo.mapper.UserWechatSubscriptionMapper;
import com.todo.service.NotificationService;
import com.todo.service.SseService;
import com.todo.service.WechatApiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderConsumer {

    private static final DateTimeFormatter REMIND_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final NotificationService notificationService;
    private final SseService sseService;
    private final ObjectMapper objectMapper;
    private final WechatApiService wechatApiService;
    private final UserWechatBindingMapper wechatBindingMapper;
    private final UserWechatSubscriptionMapper wechatSubscriptionMapper;
    private final TaskMapper taskMapper;

    @Value("${app.wechat.mp-reminder-template-id:}")
    private String mpReminderTemplateId;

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
            sendMpTemplateMessage(msg);

            if (taskReminder && msg.getTaskId() != null) {
                taskMapper.markReminderSent(msg.getTaskId(), LocalDateTime.now());
            }
        } catch (Exception e) {
            log.error("reminder consume failed: {}", msg, e);
            throw new AmqpRejectAndDontRequeueException("reminder consume failed", e);
        }
    }

    private void sendMpTemplateMessage(ReminderMessage msg) {
        if (mpReminderTemplateId == null || mpReminderTemplateId.isEmpty()) {
            return;
        }

        try {
            List<UserWechatBinding> bindings = wechatBindingMapper.selectList(
                    new LambdaQueryWrapper<UserWechatBinding>()
                            .eq(UserWechatBinding::getUserId, msg.getUserId())
                            .eq(UserWechatBinding::getAppType, "mp"));

            if (bindings.isEmpty()) {
                return;
            }

            boolean subscribed = wechatSubscriptionMapper.selectCount(
                    new LambdaQueryWrapper<UserWechatSubscription>()
                            .eq(UserWechatSubscription::getUserId, msg.getUserId())
                            .eq(UserWechatSubscription::getTemplateId, mpReminderTemplateId)
                            .eq(UserWechatSubscription::getSubscribed, true)) > 0;

            if (!subscribed) {
                return;
            }

            for (UserWechatBinding binding : bindings) {
                if (binding.getOpenid() != null) {
                    sendReminderToUser(binding.getOpenid(), msg);
                }
            }
        } catch (Exception e) {
            log.error("Failed to send MP template message for user {}", msg.getUserId(), e);
        }
    }

    private void sendReminderToUser(String openid, ReminderMessage msg) {
        Map<String, Object> data = Map.of(
                "first", Map.of("value", ReminderMessage.MODE_TASK.equals(msg.getMode()) ? "任务提醒" : "今日任务提醒"),
                "keyword1", Map.of("value", reminderDateText(msg)),
                "keyword2", Map.of("value", reminderContentText(msg)),
                "remark", Map.of("value", "点击查看详情，继续完成任务吧。")
        );

        wechatApiService.sendTemplateMessage(openid, mpReminderTemplateId, data, null);
    }

    private String reminderDateText(ReminderMessage msg) {
        if (msg.getRemindAt() != null) {
            return msg.getRemindAt().format(REMIND_TIME_FORMAT);
        }
        return msg.getTaskDate() != null ? msg.getTaskDate() : "今天";
    }

    private String reminderContentText(ReminderMessage msg) {
        if (ReminderMessage.MODE_TASK.equals(msg.getMode())) {
            return safeTaskText(msg);
        }
        return msg.getUndoneCount() + " 个未完成";
    }

    private String safeTaskText(ReminderMessage msg) {
        return msg.getTaskText() == null || msg.getTaskText().isBlank() ? "待办任务" : msg.getTaskText();
    }
}
