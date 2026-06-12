package com.example.kanban_backend.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.kanban_backend.domain.ActivityType;
import com.example.kanban_backend.domain.Board;
import com.example.kanban_backend.domain.Workspace;
import com.example.kanban_backend.mapper.AppDtoMapper;
import com.example.kanban_backend.repository.BoardRepository;
import com.example.kanban_backend.dto.board.BoardCreateRequest;
import com.example.kanban_backend.dto.board.BoardResponse;
import com.example.kanban_backend.dto.board.BoardUpdateRequest;
import com.example.kanban_backend.dto.stats.BoardStatsResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardService {

    private static final int STATS_DEFAULT_DAYS = 365;

    private final BoardRepository boardRepository;
    private final AccessService accessService;
    private final AppDtoMapper appDtoMapper;
    private final ActivityService activityService;
    private final BoardStatsService boardStatsService;

    @Transactional(readOnly = true)
    public List<BoardResponse> listByWorkspace(Long workspaceId, Long userId) {
        accessService.requireWorkspaceMember(workspaceId, userId);
        return boardRepository.findByWorkspaceIdOrderByCreatedAtAsc(workspaceId).stream()
                .map(appDtoMapper::toBoard)
                .collect(Collectors.toList());
    }

    @Transactional
    public BoardResponse create(Long workspaceId, BoardCreateRequest request, Long userId) {
        Workspace workspace = accessService.requireWorkspaceMember(workspaceId, userId);
        Board board = Board.builder()
                .workspace(workspace)
                .name(request.name())
                .description(request.description())
                .archived(false)
                .build();
        board = boardRepository.save(board);
        activityService.record(board, null, userId, ActivityType.BOARD_CREATED, Map.of("name", board.getName()));
        return appDtoMapper.toBoard(board);
    }

    @Transactional(readOnly = true)
    public BoardResponse get(Long boardId, Long userId) {
        Board board = accessService.requireBoardMember(boardId, userId);
        return appDtoMapper.toBoard(board);
    }

    @Transactional
    public BoardResponse update(Long boardId, BoardUpdateRequest request, Long userId) {
        Board board = accessService.requireBoardMember(boardId, userId);
        board.setName(request.name());
        board.setDescription(request.description());
        board.setArchived(request.archived());
        activityService.record(board, null, userId, ActivityType.BOARD_UPDATED, Map.of("name", board.getName()));
        return appDtoMapper.toBoard(board);
    }

    @Transactional
    public void delete(Long boardId, Long userId) {
        Board board = accessService.requireBoardMember(boardId, userId);
        boardRepository.delete(board);
    }

    @Transactional(readOnly = true)
    public BoardStatsResponse stats(Long boardId, java.time.Instant from, java.time.Instant to, Long userId) {
        accessService.requireBoardMember(boardId, userId);
        java.time.Instant now = java.time.Instant.now();
        java.time.Instant f = from != null ? from : now.minusSeconds(60L * 60 * 24 * STATS_DEFAULT_DAYS);
        java.time.Instant t = to != null ? to : now;
        return boardStatsService.forBoard(boardId, f, t);
    }
}
