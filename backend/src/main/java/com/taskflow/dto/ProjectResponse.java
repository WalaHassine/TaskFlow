package com.taskflow.dto;

import java.time.LocalDateTime;

import com.taskflow.model.Project;

public record ProjectResponse(Long id, String name, String description,Long ownerId, LocalDateTime createdAt) {

    public static ProjectResponse from(Project p) {
        
        return new ProjectResponse(p.getId(), p.getName(), p.getDescription(),
                                   p.getOwner().getId(), p.getCreatedAt());
    }
}