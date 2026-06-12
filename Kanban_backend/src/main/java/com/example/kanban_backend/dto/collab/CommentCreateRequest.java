package com.example.kanban_backend.dto.collab;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentCreateRequest(
        @NotBlank @Size(max = 10000) String body
) {
}
