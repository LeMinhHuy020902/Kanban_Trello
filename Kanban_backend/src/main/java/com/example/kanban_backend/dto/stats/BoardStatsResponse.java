package com.example.kanban_backend.dto.stats;

import java.util.List;

public record BoardStatsResponse(List<WeeklyCompletionRow> completedCardsByWeekAndUser) {
}
