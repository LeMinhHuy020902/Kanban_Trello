package com.example.kanban_backend.service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.kanban_backend.repository.CardRepository;
import com.example.kanban_backend.dto.stats.BoardStatsResponse;
import com.example.kanban_backend.dto.stats.WeeklyCompletionRow;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardStatsService {

    private final CardRepository cardRepository;

    @Transactional(readOnly = true)
    public BoardStatsResponse forBoard(Long boardId, Instant from, Instant to) {
        List<WeeklyCompletionRow> rows = cardRepository
                .aggregateCompletedByBoard(boardId, from, to)
                .stream()
                .map(p -> new WeeklyCompletionRow(
                        p.getWeekStart().toInstant(),
                        p.getUserId(),
                        p.getCnt()
                ))
                .collect(Collectors.toList());
        return new BoardStatsResponse(rows);
    }

    @Transactional(readOnly = true)
    public BoardStatsResponse forWorkspace(Long workspaceId, Instant from, Instant to) {
        List<WeeklyCompletionRow> rows = cardRepository
                .aggregateCompletedByWorkspace(workspaceId, from, to)
                .stream()
                .map(p -> new WeeklyCompletionRow(
                        p.getWeekStart().toInstant(),
                        p.getUserId(),
                        p.getCnt()
                ))
                .collect(Collectors.toList());
        return new BoardStatsResponse(rows);
    }
}
