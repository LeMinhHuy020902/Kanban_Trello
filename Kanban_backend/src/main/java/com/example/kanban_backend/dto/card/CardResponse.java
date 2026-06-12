package com.example.kanban_backend.dto.card;

import java.time.Instant;
import java.util.Set;

import com.example.kanban_backend.domain.CardStatus;

public record CardResponse(
        Long id,
        Long boardId,
        Long listId,
        String title,
        String description,
        Instant dueDate,
        double position,
        CardStatus status,
        Instant completedAt,
        Long completedByUserId,
        Set<Long> assigneeUserIds,
        Set<Long> labelIds
) {
}
