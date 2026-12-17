package com.taskflow.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskflow.dto.CommentRequest;
import com.taskflow.dto.CommentResponse;
import com.taskflow.model.Comment;
import com.taskflow.model.Task;
import com.taskflow.repository.CommentRepository;
import com.taskflow.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor @Transactional
public class CommentService {
    private final CommentRepository comments;
    private final UserRepository users;
    private final TaskService taskService;

    @Transactional(readOnly = true)
    public List<CommentResponse> list(Long taskId, String email) {
        taskService.findWithAccess(taskId, email);
        return comments.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
            .map(CommentResponse::from).toList();
    }

    public CommentResponse add(Long taskId, CommentRequest r, String email) {
        Task t = taskService.findWithAccess(taskId, email);
        Comment c = new Comment();
        c.setContent(r.content());
        c.setTask(t);
        c.setAuthor(users.findByEmail(email).orElseThrow());
        return CommentResponse.from(comments.save(c));
    }
}