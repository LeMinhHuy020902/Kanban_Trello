package com.example.kanban_backend.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.kanban_backend.security.SecurityUtils;
import com.example.kanban_backend.service.ActivityQueryService;
import com.example.kanban_backend.dto.activity.ActivityResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityQueryService activityQueryService;

    @GetMapping("/boards/{boardId}/activities")
    public Page<ActivityResponse> boardActivities(@PathVariable Long boardId, Pageable pageable) {
        return activityQueryService.pageForBoard(boardId, SecurityUtils.requireUserId(), pageable);
    }

    @GetMapping("/cards/{cardId}/activities")
    public Page<ActivityResponse> cardActivities(@PathVariable Long cardId, Pageable pageable) {
        return activityQueryService.pageForCard(cardId, SecurityUtils.requireUserId(), pageable);
    }
}
