package com.todo.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReminderMessage {
    public static final String MODE_DAILY = "DAILY";
    public static final String MODE_TASK = "TASK";

    private String mode;
    private Long userId;
    private Long taskId;
    private String taskText;
    private int undoneCount;
    private String taskDate;
    private LocalDateTime remindAt;

    public static ReminderMessage daily(Long userId, int undoneCount, String taskDate) {
        ReminderMessage msg = new ReminderMessage();
        msg.setMode(MODE_DAILY);
        msg.setUserId(userId);
        msg.setUndoneCount(undoneCount);
        msg.setTaskDate(taskDate);
        return msg;
    }

    public static ReminderMessage task(Long userId, Long taskId, String taskText, LocalDateTime remindAt) {
        ReminderMessage msg = new ReminderMessage();
        msg.setMode(MODE_TASK);
        msg.setUserId(userId);
        msg.setTaskId(taskId);
        msg.setTaskText(taskText);
        msg.setRemindAt(remindAt);
        return msg;
    }
}
