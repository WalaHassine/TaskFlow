package com.taskflow.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskflow.dto.ProjectRequest;
import com.taskflow.dto.ProjectResponse;
import com.taskflow.exception.ForbiddenException;
import com.taskflow.exception.NotFoundException;
import com.taskflow.model.Project;
import com.taskflow.model.User;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor @Transactional
public class ProjectService {
    private final ProjectRepository projects;
    private final UserRepository users;

    public ProjectResponse create(ProjectRequest r, String email) {
        Project p = new Project();
        p.setName(r.name());
        p.setDescription(r.description());
        p.setOwner(users.findByEmail(email).orElseThrow());
        return ProjectResponse.from(projects.save(p));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> list(String email) {
        return projects.findAllForUser(email).stream().map(ProjectResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse get(Long id, String email) {
        return ProjectResponse.from(requireAccess(id, email));
    }

    public ProjectResponse update(Long id, ProjectRequest r, String email) {
        Project p = requireOwner(id, email);
        p.setName(r.name());
        p.setDescription(r.description());
        return ProjectResponse.from(p);
    }

    public void delete(Long id, String email) {
        projects.delete(requireOwner(id, email));      // règle : seul le propriétaire supprime
    }

    public void addMember(Long projectId, Long userId, String email) {
        Project p = requireOwner(projectId, email);
        User u = users.findById(userId)
            .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + userId));
        p.getMembers().add(u);
    }

    // ---- règles d'accès (réutilisées par TaskService et CommentService) ----
    public boolean isMember(Project p, String email) {
        return p.getOwner().getEmail().equals(email)
            || p.getMembers().stream().anyMatch(m -> m.getEmail().equals(email));
    }

    public Project requireAccess(Long id, String email) {
        Project p = projects.findById(id)
            .orElseThrow(() -> new NotFoundException("Projet introuvable : " + id));
        if (!isMember(p, email)) throw new ForbiddenException("Accès refusé à ce projet");
        return p;
    }

    private Project requireOwner(Long id, String email) {
        Project p = requireAccess(id, email);
        if (!p.getOwner().getEmail().equals(email))
            throw new ForbiddenException("Seul le propriétaire peut effectuer cette action");
        return p;
    }
}