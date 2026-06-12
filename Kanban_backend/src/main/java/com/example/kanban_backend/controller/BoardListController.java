package com.example.kanban_backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.kanban_backend.security.SecurityUtils;
import com.example.kanban_backend.service.BoardListService;
import com.example.kanban_backend.dto.board.BoardListCreateRequest;
import com.example.kanban_backend.dto.board.BoardListReorderRequest;
import com.example.kanban_backend.dto.board.BoardListResponse;
import com.example.kanban_backend.dto.board.BoardListUpdateRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/boards/{boardId}/lists")
@RequiredArgsConstructor
public class BoardListController {

    private final BoardListService boardListService;

    @GetMapping
    public List<BoardListResponse> list(@PathVariable Long boardId) {
        return boardListService.list(boardId, SecurityUtils.requireUserId());
    }

    @PostMapping
    public BoardListResponse create(@PathVariable Long boardId, @Valid @RequestBody BoardListCreateRequest request) {
        return boardListService.create(boardId, request, SecurityUtils.requireUserId());
    }

    @PatchMapping("/reorder")
    public void reorder(@PathVariable Long boardId, @Valid @RequestBody BoardListReorderRequest request) {
        boardListService.reorder(boardId, request, SecurityUtils.requireUserId());
    }

    @PatchMapping("/{listId}")
    public BoardListResponse update(
            @PathVariable Long boardId,
            @PathVariable Long listId,
            @Valid @RequestBody BoardListUpdateRequest request
    ) {
        return boardListService.update(boardId, listId, request, SecurityUtils.requireUserId());
    }

    @DeleteMapping("/{listId}")
    public void delete(@PathVariable Long boardId, @PathVariable Long listId) {
        boardListService.delete(boardId, listId, SecurityUtils.requireUserId());
    }
}
