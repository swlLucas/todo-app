package com.todo.scheduler;

import com.todo.config.RabbitMqConfig;
import com.todo.entity.Task;
import com.todo.mapper.TaskMapper;
import com.todo.mq.ReminderMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final TaskMapper taskMapper;
    private final RabbitTemplate rabbitTemplate;

    /** 每天 08:00 上海时间，向有未完成任务的用户发提醒 */
    @Scheduled(cron = "0 0 8 * * *", zone = "Asia/Shanghai")
    public void sendDailyReminders() {
        String today = LocalDate.now().toString();
        List<Map<String, Object>> rows = taskMapper.selectUsersWithUndoneTasksToday();
        log.info("reminder scheduler: {} users have undone tasks on {}", rows.size(), today);
        for (Map<String, Object> row : rows) {
            Long userId = ((Number) row.get("userId")).longValue();
            int count   = ((Number) row.get("undoneCount")).intValue();
            ReminderMessage msg = ReminderMessage.daily(userId, count, today);
            rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE, RabbitMqConfig.KEY_REMINDER, msg);
        }
    }

    @Scheduled(cron = "0 * * * * *", zone = "Asia/Shanghai")
    public void sendDueTaskReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Task> tasks = taskMapper.selectDueReminderTasks(now);
        if (!tasks.isEmpty()) {
            log.info("reminder scheduler: {} due task reminders", tasks.size());
        }
        for (Task task : tasks) {
            ReminderMessage msg = ReminderMessage.task(
                    task.getUserId(), task.getId(), task.getText(), task.getRemindAt());
            rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE, RabbitMqConfig.KEY_REMINDER, msg);
        }
    }
}
