package com.example.kanban_backend.dto.collab;

import java.time.Instant;

public record CommentResponse(Long id, Long cardId, Long authorUserId, String body, Instant createdAt) {
}
