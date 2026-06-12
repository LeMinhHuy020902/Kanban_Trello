package com.example.kanban_backend.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.kanban_backend.security.SecurityUtils;
import com.example.kanban_backend.service.BoardService;
import com.example.kanban_backend.dto.board.BoardCreateRequest;
import com.example.kanban_backend.dto.board.BoardResponse;
import com.example.kanban_backend.dto.board.BoardUpdateRequest;
import com.example.kanban_backend.dto.stats.BoardStatsResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    @GetMapping("/workspaces/{workspaceId}/boards")
    public List<BoardResponse> listByWorkspace(@PathVariable Long workspaceId) {
        return boardService.listByWorkspace(workspaceId, SecurityUtils.requireUserId());
    }

    @PostMapping("/workspaces/{workspaceId}/boards")
    public BoardResponse create(@PathVariable Long workspaceId, @Valid @RequestBody BoardCreateRequest request) {
        return boardService.create(workspaceId, request, SecurityUtils.requireUserId());
    }

    @GetMapping("/boards/{boardId}")
    public BoardResponse get(@PathVariable Long boardId) {
        return boardService.get(boardId, SecurityUtils.requireUserId());
    }

    @PatchMapping("/boards/{boardId}")
    public BoardResponse update(@PathVariable Long boardId, @Valid @RequestBody BoardUpdateRequest request) {
        return boardService.update(boardId, request, SecurityUtils.requireUserId());
    }

    @DeleteMapping("/boards/{boardId}")
    public void delete(@PathVariable Long boardId) {
        boardService.delete(boardId, SecurityUtils.requireUserId());
    }

    @GetMapping("/boards/{boardId}/stats")
    public BoardStatsResponse stats(
            @PathVariable Long boardId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return boardService.stats(boardId, from, to, SecurityUtils.requireUserId());
    }
}
