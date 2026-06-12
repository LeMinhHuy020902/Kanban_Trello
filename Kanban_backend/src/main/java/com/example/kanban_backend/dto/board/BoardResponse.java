package com.example.kanban_backend.dto.board;

import java.time.Instant;

public record BoardResponse(Long id, Long workspaceId, String name, String description, boolean archived, Instant createdAt) {
}
