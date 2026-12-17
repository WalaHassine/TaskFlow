package com.taskflow.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.dto.StatsResponse;
import com.taskflow.service.TaskService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController @RequestMapping("/api/stats") @RequiredArgsConstructor
@Tag(name = "Statistiques")
@SecurityRequirement(name = "bearerAuth")
public class StatsController {
    private final TaskService taskService;

    @Operation(summary = "Mes tâches assignées par statut (dashboard)")
    @GetMapping
    public StatsResponse stats(Principal p) { return taskService.stats(p.getName()); }
}