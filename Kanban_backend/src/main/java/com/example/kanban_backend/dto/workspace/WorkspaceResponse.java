package com.example.kanban_backend.dto.workspace;

import java.time.Instant;

public record WorkspaceResponse(Long id, String name, Long ownerUserId, Instant createdAt) {
}
