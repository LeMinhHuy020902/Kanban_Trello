package com.example.kanban_backend.dto.card;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CardCreateRequest(
        @NotBlank @Size(max = 500) String title,
        @Size(max = 10000) String description,
        Instant dueDate
) {
}
