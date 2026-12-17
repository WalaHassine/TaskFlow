package com.taskflow.dto;

import java.time.LocalDateTime;

import com.taskflow.model.Comment;

public record CommentResponse(Long id, String content, Long taskId,
                              String authorUsername, LocalDateTime createdAt) {
    public static CommentResponse from(Comment c) {
        return new CommentResponse(c.getId(), c.getContent(), c.getTask().getId(),
                                   c.getAuthor().getUsername(), c.getCreatedAt());
    }
}