package com.taskflow.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskflow.dto.StatsResponse;
import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;
import com.taskflow.exception.BadRequestException;
import com.taskflow.exception.NotFoundException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.model.User;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor @Transactional
public class TaskService {
    private final TaskRepository tasks;
    private final UserRepository users;
    private final ProjectService projectService;

    @Transactional(readOnly = true)
    public List<TaskResponse> listByProject(Long projectId, TaskStatus status,
                                            Priority priority, String email) {
        projectService.requireAccess(projectId, email);
        return tasks.findByProjectId(projectId).stream()
            .filter(t -> status == null || t.getStatus() == status)
            .filter(t -> priority == null || t.getPriority() == priority)
            .map(TaskResponse::from).toList();
    }

    public TaskResponse create(Long projectId, TaskRequest r, String email) {
        Project p = projectService.requireAccess(projectId, email);
        Task t = new Task();
        t.setProject(p);
        apply(t, r, p);
        return TaskResponse.from(tasks.save(t));
    }

    @Transactional(readOnly = true)
    public TaskResponse get(Long id, String email) {
        return TaskResponse.from(findWithAccess(id, email));
    }

    public TaskResponse update(Long id, TaskRequest r, String email) {
        Task t = findWithAccess(id, email);
        apply(t, r, t.getProject());
        return TaskResponse.from(t);
    }

    public void delete(Long id, String email) {
        tasks.delete(findWithAccess(id, email));
    }

    public TaskResponse changeStatus(Long id, TaskStatus newStatus, String email) {
        Task t = findWithAccess(id, email);
        if (Math.abs(newStatus.ordinal() - t.getStatus().ordinal()) != 1)
            throw new BadRequestException("Transition interdite : " + t.getStatus() + " -> " + newStatus);
        t.setStatus(newStatus);
        t.setUpdatedAt(LocalDateTime.now());
        return TaskResponse.from(t);
    }

    @Transactional(readOnly = true)
    public StatsResponse stats(String email) {
        return new StatsResponse(
            tasks.countByAssigneeEmailAndStatus(email, TaskStatus.TODO),
            tasks.countByAssigneeEmailAndStatus(email, TaskStatus.IN_PROGRESS),
            tasks.countByAssigneeEmailAndStatus(email, TaskStatus.DONE));
    }

    // ---- helpers ----
    public Task findWithAccess(Long id, String email) {
        Task t = tasks.findById(id)
            .orElseThrow(() -> new NotFoundException("Tâche introuvable : " + id));
        projectService.requireAccess(t.getProject().getId(), email);
        return t;
    }

    private void apply(Task t, TaskRequest r, Project p) {
        t.setTitle(r.title());
        t.setDescription(r.description());
        t.setDueDate(r.dueDate());
        t.setPriority(r.priority() != null ? r.priority() : Priority.MEDIUM);
        if (r.assigneeId() == null) {
            t.setAssignee(null);
        } else {
            User u = users.findById(r.assigneeId())
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + r.assigneeId()));
            if (!projectService.isMember(p, u.getEmail()))
                throw new BadRequestException("L'utilisateur n'est pas membre du projet");
            t.setAssignee(u);
        }
        t.setUpdatedAt(LocalDateTime.now());
    }
}