package com.example.kanban_backend.dto.card;

import jakarta.validation.constraints.NotNull;

public record CardMoveRequest(
        @NotNull Long targetListId,
        Long beforeCardId,
        Long afterCardId
) {
}
