package com.taskflow.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.dto.CommentRequest;
import com.taskflow.dto.CommentResponse;
import com.taskflow.service.CommentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController @RequestMapping("/api/tasks/{taskId}/comments") @RequiredArgsConstructor
@Tag(name = "Commentaires")
@SecurityRequirement(name = "bearerAuth")
public class CommentController {
    private final CommentService service;

    @Operation(summary = "Lister les commentaires d'une tâche")
    @GetMapping
    public List<CommentResponse> list(@PathVariable Long taskId, Principal p) {
        return service.list(taskId, p.getName());
    }

    @Operation(summary = "Ajouter un commentaire")
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse add(@PathVariable Long taskId, @Valid @RequestBody CommentRequest r, Principal p) {
        return service.add(taskId, r, p.getName());
    }
}