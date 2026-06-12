package com.example.kanban_backend.dto.collab;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChecklistItemRequest(
        @NotBlank @Size(max = 500) String title,
        boolean done
) {
}
