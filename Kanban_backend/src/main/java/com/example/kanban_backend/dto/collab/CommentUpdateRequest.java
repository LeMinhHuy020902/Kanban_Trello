package com.example.kanban_backend.dto.collab;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentUpdateRequest(
        @NotBlank @Size(max = 10000) String body
) {
}
