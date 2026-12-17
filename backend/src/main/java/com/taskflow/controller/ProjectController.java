package com.taskflow.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.dto.ProjectRequest;
import com.taskflow.dto.ProjectResponse;
import com.taskflow.service.ProjectService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController @RequestMapping("/api/projects") @RequiredArgsConstructor
@Tag(name = "Projets")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {
    private final ProjectService service;

    @Operation(summary = "Lister mes projets")
    @GetMapping
    public List<ProjectResponse> list(Principal p) { return service.list(p.getName()); }

    @Operation(summary = "Créer un projet")
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody ProjectRequest r, Principal p) {
        return service.create(r, p.getName());
    }

    @Operation(summary = "Détail d'un projet")
    @GetMapping("/{id}")
    public ProjectResponse get(@PathVariable Long id, Principal p) { return service.get(id, p.getName()); }

    @Operation(summary = "Modifier un projet (propriétaire)")
    @PutMapping("/{id}")
    public ProjectResponse update(@PathVariable Long id, @Valid @RequestBody ProjectRequest r, Principal p) {
        return service.update(id, r, p.getName());
    }

    @Operation(summary = "Supprimer un projet (propriétaire)")
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Principal p) { service.delete(id, p.getName()); }

    @Operation(summary = "Ajouter un membre au projet (propriétaire)")
    @PostMapping("/{id}/members/{userId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addMember(@PathVariable Long id, @PathVariable Long userId, Principal p) {
        service.addMember(id, userId, p.getName());
    }
}