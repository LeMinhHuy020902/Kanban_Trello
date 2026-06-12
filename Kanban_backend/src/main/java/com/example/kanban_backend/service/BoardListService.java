package com.example.kanban_backend.service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.kanban_backend.domain.ActivityType;
import com.example.kanban_backend.domain.Board;
import com.example.kanban_backend.domain.BoardList;
import com.example.kanban_backend.exception.ResourceNotFoundException;
import com.example.kanban_backend.mapper.AppDtoMapper;
import com.example.kanban_backend.repository.BoardListRepository;
import com.example.kanban_backend.dto.board.BoardListCreateRequest;
import com.example.kanban_backend.dto.board.BoardListReorderRequest;
import com.example.kanban_backend.dto.board.BoardListResponse;
import com.example.kanban_backend.dto.board.BoardListUpdateRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardListService {

    private static final double STEP = 1024.0;

    private final BoardListRepository boardListRepository;
    private final AccessService accessService;
    private final AppDtoMapper appDtoMapper;
    private final ActivityService activityService;

    @Transactional(readOnly = true)
    public List<BoardListResponse> list(Long boardId, Long userId) {
        accessService.requireBoardMember(boardId, userId);
        return boardListRepository.findByBoardIdOrderByPositionAsc(boardId).stream()
                .map(appDtoMapper::toBoardList)
                .collect(Collectors.toList());
    }

    @Transactional
    public BoardListResponse create(Long boardId, BoardListCreateRequest request, Long userId) {
        Board board = accessService.requireBoardMember(boardId, userId);
        double nextPos = boardListRepository.findByBoardIdOrderByPositionAsc(boardId).stream()
                .mapToDouble(BoardList::getPosition)
                .max()
                .orElse(0) + STEP;
        BoardList list = BoardList.builder()
                .board(board)
                .title(request.title())
                .position(nextPos)
                .build();
        list = boardListRepository.save(list);
        activityService.record(board, null, userId, ActivityType.LIST_CREATED, Map.of("listId", list.getId(), "title", list.getTitle()));
        return appDtoMapper.toBoardList(list);
    }

    @Transactional
    public BoardListResponse update(Long boardId, Long listId, BoardListUpdateRequest request, Long userId) {
        Board board = accessService.requireBoardMember(boardId, userId);
        BoardList list = boardListRepository.findByIdAndBoardId(listId, boardId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found"));
        list.setTitle(request.title());
        activityService.record(board, null, userId, ActivityType.LIST_UPDATED, Map.of("listId", list.getId()));
        return appDtoMapper.toBoardList(list);
    }

    @Transactional
    public void delete(Long boardId, Long listId, Long userId) {
        Board board = accessService.requireBoardMember(boardId, userId);
        BoardList list = boardListRepository.findByIdAndBoardId(listId, boardId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found"));
        boardListRepository.delete(list);
        activityService.record(board, null, userId, ActivityType.LIST_DELETED, Map.of("listId", listId));
    }

    @Transactional
    public void reorder(Long boardId, BoardListReorderRequest request, Long userId) {
        Board board = accessService.requireBoardMember(boardId, userId);
        List<BoardList> existing = boardListRepository.findByBoardIdOrderByPositionAsc(boardId);
        Set<Long> expected = existing.stream().map(BoardList::getId).collect(Collectors.toCollection(HashSet::new));
        Set<Long> provided = new HashSet<>(request.orderedListIds());
        if (!expected.equals(provided)) {
            throw new ResourceNotFoundException("orderedListIds must match all lists on the board");
        }
        Map<Long, BoardList> byId = existing.stream().collect(Collectors.toMap(BoardList::getId, l -> l));
        for (int i = 0; i < request.orderedListIds().size(); i++) {
            BoardList list = byId.get(request.orderedListIds().get(i));
            list.setPosition((i + 1) * STEP);
        }
        boardListRepository.saveAll(existing);
        activityService.record(board, null, userId, ActivityType.LIST_REORDERED, Map.of("order", request.orderedListIds()));
    }
}
