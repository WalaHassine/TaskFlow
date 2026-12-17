package com.taskflow.dto;

import com.taskflow.model.TaskStatus;

import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull TaskStatus status) {}
