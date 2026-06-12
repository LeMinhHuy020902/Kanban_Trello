package com.example.kanban_backend.dto.stats;

import java.time.Instant;

public record WeeklyCompletionRow(Instant weekStart, Long userId, long count) {
}
