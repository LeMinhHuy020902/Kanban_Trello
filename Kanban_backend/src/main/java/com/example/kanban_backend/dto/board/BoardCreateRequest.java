package com.example.kanban_backend.dto.board;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BoardCreateRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 4000) String description
) {
}
