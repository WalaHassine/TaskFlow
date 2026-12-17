package com.taskflow.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.dto.StatusRequest;
import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;
import com.taskflow.model.Priority;
import com.taskflow.model.TaskStatus;
import com.taskflow.service.TaskService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequestMapping("/api")
@RestController @RequiredArgsConstructor
@Tag(name = "Tâches")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {
    private final TaskService service;

    @Operation(summary = "Tâches d'un projet (filtres optionnels)")
    @GetMapping("/projects/{projectId}/tasks")
    public List<TaskResponse> list(@PathVariable Long projectId,
                                   @RequestParam(required = false) TaskStatus status,
                                   @RequestParam(required = false) Priority priority,
                                   Principal p) {
        return service.listByProject(projectId, status, priority, p.getName());
    }

    @Operation(summary = "Créer une tâche")
    @PostMapping("/projects/{projectId}/tasks") @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@PathVariable Long projectId, @Valid @RequestBody TaskRequest r, Principal p) {
        return service.create(projectId, r, p.getName());
    }

    @Operation(summary = "Détail d'une tâche")
    @GetMapping("/tasks/{id}")
    public TaskResponse get(@PathVariable Long id, Principal p) { return service.get(id, p.getName()); }

    @Operation(summary = "Modifier une tâche")
    @PutMapping("/tasks/{id}")
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest r, Principal p) {
        return service.update(id, r, p.getName());
    }

    @Operation(summary = "Supprimer une tâche")
    @DeleteMapping("/tasks/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Principal p) { service.delete(id, p.getName()); }

    @Operation(summary = "Changer le statut (Kanban)")
    @PatchMapping("/tasks/{id}/status")
    public TaskResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest r, Principal p) {
        return service.changeStatus(id, r.status(), p.getName());
    }
}
