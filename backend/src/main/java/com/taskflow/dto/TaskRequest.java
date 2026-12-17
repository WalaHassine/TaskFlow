package com.taskflow.dto;

import java.time.LocalDate;

import com.taskflow.model.Priority;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(
    @NotBlank @Size(max = 150) String title,
    String description,
    Priority priority,
    @FutureOrPresent LocalDate dueDate,
    Long assigneeId) {}