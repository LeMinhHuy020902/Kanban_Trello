package com.example.kanban_backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.kanban_backend.domain.DueDateStatus;
import com.example.kanban_backend.security.SecurityUtils;
import com.example.kanban_backend.service.CardService;
import com.example.kanban_backend.dto.card.CardCreateRequest;
import com.example.kanban_backend.dto.card.CardMoveRequest;
import com.example.kanban_backend.dto.card.CardResponse;
import com.example.kanban_backend.dto.card.CardUpdateRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @GetMapping("/boards/{boardId}/cards")
    public List<CardResponse> filter(
            @PathVariable Long boardId,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) Long labelId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) DueDateStatus dueStatus
    ) {
        return cardService.filter(boardId, SecurityUtils.requireUserId(), assigneeId, labelId, q, dueStatus);
    }

    @PostMapping("/lists/{listId}/cards")
    public CardResponse create(@PathVariable Long listId, @Valid @RequestBody CardCreateRequest request) {
        return cardService.create(listId, request, SecurityUtils.requireUserId());
    }

    @GetMapping("/cards/{cardId}")
    public CardResponse get(@PathVariable Long cardId) {
        return cardService.get(cardId, SecurityUtils.requireUserId());
    }

    @PatchMapping("/cards/{cardId}")
    public CardResponse update(@PathVariable Long cardId, @Valid @RequestBody CardUpdateRequest request) {
        return cardService.update(cardId, request, SecurityUtils.requireUserId());
    }

    @DeleteMapping("/cards/{cardId}")
    public void delete(@PathVariable Long cardId) {
        cardService.delete(cardId, SecurityUtils.requireUserId());
    }

    @PatchMapping("/boards/{boardId}/cards/{cardId}/move")
    public CardResponse move(
            @PathVariable Long boardId,
            @PathVariable Long cardId,
            @Valid @RequestBody CardMoveRequest request
    ) {
        return cardService.move(boardId, cardId, request, SecurityUtils.requireUserId());
    }
}
