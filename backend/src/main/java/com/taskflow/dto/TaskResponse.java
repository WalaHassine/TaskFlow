package com.taskflow.dto;

import java.time.LocalDate;

import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.model.User;

public record TaskResponse(Long id, String title, String description,
                           TaskStatus status, Priority priority, LocalDate dueDate,
                           Long projectId, Long assigneeId, String assigneeUsername) {
    public static TaskResponse from(Task t) {
        User a = t.getAssignee();
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(),
            t.getStatus(), t.getPriority(), t.getDueDate(), t.getProject().getId(),
            a == null ? null : a.getId(), a == null ? null : a.getUsername());
    }
}
