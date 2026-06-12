package com.example.kanban_backend.dto.board;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;

public record BoardListReorderRequest(
        @NotEmpty List<Long> orderedListIds
) {
}
