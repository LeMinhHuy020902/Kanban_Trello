package com.example.kanban_backend.dto.card;

import java.time.Instant;

import com.example.kanban_backend.domain.CardStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CardUpdateRequest(
        @NotBlank @Size(max = 500) String title,
        @Size(max = 10000) String description,
        Instant dueDate,
        @NotNull CardStatus status
) {
}
