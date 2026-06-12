package com.example.kanban_backend.dto.activity;

import java.time.Instant;

import com.example.kanban_backend.domain.ActivityType;

public record ActivityResponse(Long id, Long boardId, Long cardId, Long actorUserId, ActivityType type, String payloadJson, Instant createdAt) {
}
