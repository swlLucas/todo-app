package com.todo.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReminderMessage {
    private Long userId;
    private int undoneCount;
    private String taskDate;
}
