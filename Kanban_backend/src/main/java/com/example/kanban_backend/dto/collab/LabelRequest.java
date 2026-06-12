package com.example.kanban_backend.dto.collab;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LabelRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 32) String color
) {
}
