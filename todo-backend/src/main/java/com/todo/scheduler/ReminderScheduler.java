package com.todo.scheduler;

import com.todo.config.RabbitMqConfig;
import com.todo.entity.Task;
import com.todo.entity.User;
import com.todo.mapper.TaskMapper;
import com.todo.mapper.UserMapper;
import com.todo.mq.ReminderMessage;
import com.todo.service.TaskMutationService;
import com.todo.service.TemplateService;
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
    private final UserMapper userMapper;
    private final RabbitTemplate rabbitTemplate;
    private final TemplateService templateService;
    private final TaskMutationService taskMutationService;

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

    /** 每天 00:05 自动为所有启用用户生成当天适用模板。 */
    @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Shanghai")
    public void generateDailyTemplates() {
        List<User> users = userMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .eq(User::getEnabled, true));
        int total = 0;
        for (User user : users) {
            try {
                total += templateService.generateToday(user.getId()).getGenerated();
            } catch (Exception e) {
                log.warn("generate daily templates failed for user {}: {}", user.getId(), e.getMessage());
            }
        }
        log.info("daily template scheduler: generated {} tasks for {} users", total, users.size());
    }

    /** 每天 00:30 清理 30 天前进入回收站的任务和关联数据。 */
    @Scheduled(cron = "0 30 0 * * *", zone = "Asia/Shanghai")
    public void purgeExpiredTrash() {
        int purged = taskMutationService.purgeExpiredTrash(LocalDateTime.now().minusDays(30));
        if (purged > 0) {
            log.info("trash scheduler: purged {} expired tasks", purged);
        }
    }
}
