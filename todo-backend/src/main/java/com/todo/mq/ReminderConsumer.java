package com.todo.mq;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.config.RabbitMqConfig;
import com.todo.entity.Notification;
import com.todo.entity.UserWechatBinding;
import com.todo.entity.UserWechatSubscription;
import com.todo.mapper.UserWechatBindingMapper;
import com.todo.mapper.UserWechatSubscriptionMapper;
import com.todo.service.NotificationService;
import com.todo.service.SseService;
import com.todo.service.WechatApiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderConsumer {

    private final NotificationService notificationService;
    private final SseService sseService;
    private final ObjectMapper objectMapper;
    private final WechatApiService wechatApiService;
    private final UserWechatBindingMapper wechatBindingMapper;
    private final UserWechatSubscriptionMapper wechatSubscriptionMapper;

    @Value("${app.wechat.mp-reminder-template-id:}")
    private String mpReminderTemplateId;

    @RabbitListener(queues = RabbitMqConfig.QUEUE_REMINDER)
    public void consume(ReminderMessage msg) {
        try {
            String title   = "今日任务提醒";
            String content = String.format("你今天还有 %d 个任务未完成，加油！", msg.getUndoneCount());

            Notification n = notificationService.save(
                    msg.getUserId(), "task_reminder", title, content, null);

            String payload = objectMapper.writeValueAsString(n);
            sseService.push(msg.getUserId(), "notification", payload);

            // 公众号模板消息推送
            sendMpTemplateMessage(msg);
        } catch (Exception e) {
            log.error("reminder consume failed: {}", msg, e);
        }
    }

    /**
     * 向已绑定公众号且已订阅的用户发送模板消息。
     */
    private void sendMpTemplateMessage(ReminderMessage msg) {
        if (mpReminderTemplateId == null || mpReminderTemplateId.isEmpty()) {
            return; // 未配置模板 ID，跳过
        }

        try {
            // 查找用户的公众号绑定
            List<UserWechatBinding> bindings = wechatBindingMapper.selectList(
                    new LambdaQueryWrapper<UserWechatBinding>()
                            .eq(UserWechatBinding::getUserId, msg.getUserId())
                            .eq(UserWechatBinding::getAppType, "mp"));

            if (bindings.isEmpty()) {
                return; // 未绑定公众号
            }

            // 检查用户是否订阅了该模板
            boolean subscribed = wechatSubscriptionMapper.selectCount(
                    new LambdaQueryWrapper<UserWechatSubscription>()
                            .eq(UserWechatSubscription::getUserId, msg.getUserId())
                            .eq(UserWechatSubscription::getTemplateId, mpReminderTemplateId)
                            .eq(UserWechatSubscription::getSubscribed, true)) > 0;

            if (!subscribed) {
                return;
            }

            for (UserWechatBinding binding : bindings) {
                if (binding.getOpenid() == null) continue;
                sendReminderToUser(binding.getOpenid(), msg);
            }
        } catch (Exception e) {
            log.error("Failed to send MP template message for user {}", msg.getUserId(), e);
        }
    }

    private void sendReminderToUser(String openid, ReminderMessage msg) {
        Map<String, Object> data = Map.of(
                "first",    Map.of("value", "任务提醒"),
                "keyword1", Map.of("value", msg.getTaskDate() != null ? msg.getTaskDate() : "今天"),
                "keyword2", Map.of("value", msg.getUndoneCount() + " 个未完成"),
                "remark",   Map.of("value", "点击查看详情，继续完成任务吧！")
        );

        // 点击消息跳转到 H5 首页
        wechatApiService.sendTemplateMessage(openid, mpReminderTemplateId, data, null);
    }
}
