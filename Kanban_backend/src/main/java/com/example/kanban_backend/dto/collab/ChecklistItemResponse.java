package com.example.kanban_backend.dto.collab;

public record ChecklistItemResponse(Long id, Long cardId, String title, boolean done, double position) {
}
