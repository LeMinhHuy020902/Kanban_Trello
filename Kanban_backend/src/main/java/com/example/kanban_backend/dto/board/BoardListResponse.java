package com.example.kanban_backend.dto.board;

public record BoardListResponse(Long id, Long boardId, String title, double position) {
}
