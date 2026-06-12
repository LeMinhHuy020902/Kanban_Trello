package com.example.kanban_backend.dto.board;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BoardListUpdateRequest(
        @NotBlank @Size(max = 255) String title
) {
}
