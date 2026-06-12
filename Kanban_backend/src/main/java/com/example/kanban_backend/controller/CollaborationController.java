package com.example.kanban_backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.kanban_backend.security.SecurityUtils;
import com.example.kanban_backend.service.CollaborationService;
import com.example.kanban_backend.dto.card.CardResponse;
import com.example.kanban_backend.dto.collab.AssigneeIdsRequest;
import com.example.kanban_backend.dto.collab.ChecklistItemRequest;
import com.example.kanban_backend.dto.collab.ChecklistItemResponse;
import com.example.kanban_backend.dto.collab.CommentCreateRequest;
import com.example.kanban_backend.dto.collab.CommentResponse;
import com.example.kanban_backend.dto.collab.CommentUpdateRequest;
import com.example.kanban_backend.dto.collab.LabelRequest;
import com.example.kanban_backend.dto.collab.LabelResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CollaborationController {

    private final CollaborationService collaborationService;

    @GetMapping("/cards/{cardId}/comments")
    public List<CommentResponse> listComments(@PathVariable Long cardId) {
        return collaborationService.listComments(cardId, SecurityUtils.requireUserId());
    }

    @PostMapping("/cards/{cardId}/comments")
    public CommentResponse addComment(@PathVariable Long cardId, @Valid @RequestBody CommentCreateRequest request) {
        return collaborationService.addComment(cardId, request, SecurityUtils.requireUserId());
    }

    @PatchMapping("/comments/{commentId}")
    public CommentResponse updateComment(@PathVariable Long commentId, @Valid @RequestBody CommentUpdateRequest request) {
        return collaborationService.updateComment(commentId, request, SecurityUtils.requireUserId());
    }

    @DeleteMapping("/comments/{commentId}")
    public void deleteComment(@PathVariable Long commentId) {
        collaborationService.deleteComment(commentId, SecurityUtils.requireUserId());
    }

    @GetMapping("/cards/{cardId}/checklist-items")
    public List<ChecklistItemResponse> listChecklist(@PathVariable Long cardId) {
        return collaborationService.listChecklist(cardId, SecurityUtils.requireUserId());
    }

    @PostMapping("/cards/{cardId}/checklist-items")
    public ChecklistItemResponse addChecklist(@PathVariable Long cardId, @Valid @RequestBody ChecklistItemRequest request) {
        return collaborationService.addChecklistItem(cardId, request, SecurityUtils.requireUserId());
    }

    @PatchMapping("/checklist-items/{itemId}")
    public ChecklistItemResponse updateChecklist(@PathVariable Long itemId, @Valid @RequestBody ChecklistItemRequest request) {
        return collaborationService.updateChecklistItem(itemId, request, SecurityUtils.requireUserId());
    }

    @DeleteMapping("/checklist-items/{itemId}")
    public void deleteChecklist(@PathVariable Long itemId) {
        collaborationService.deleteChecklistItem(itemId, SecurityUtils.requireUserId());
    }

    @GetMapping("/boards/{boardId}/labels")
    public List<LabelResponse> listLabels(@PathVariable Long boardId) {
        return collaborationService.listLabels(boardId, SecurityUtils.requireUserId());
    }

    @PostMapping("/boards/{boardId}/labels")
    public LabelResponse createLabel(@PathVariable Long boardId, @Valid @RequestBody LabelRequest request) {
        return collaborationService.createLabel(boardId, request, SecurityUtils.requireUserId());
    }

    @PatchMapping("/labels/{labelId}")
    public LabelResponse updateLabel(@PathVariable Long labelId, @Valid @RequestBody LabelRequest request) {
        return collaborationService.updateLabel(labelId, request, SecurityUtils.requireUserId());
    }

    @DeleteMapping("/labels/{labelId}")
    public void deleteLabel(@PathVariable Long labelId) {
        collaborationService.deleteLabel(labelId, SecurityUtils.requireUserId());
    }

    @PostMapping("/cards/{cardId}/labels/{labelId}")
    public CardResponse addLabelToCard(@PathVariable Long cardId, @PathVariable Long labelId) {
        return collaborationService.addLabelToCard(cardId, labelId, SecurityUtils.requireUserId());
    }

    @DeleteMapping("/cards/{cardId}/labels/{labelId}")
    public CardResponse removeLabelFromCard(@PathVariable Long cardId, @PathVariable Long labelId) {
        return collaborationService.removeLabelFromCard(cardId, labelId, SecurityUtils.requireUserId());
    }

    @PutMapping("/cards/{cardId}/assignees")
    public CardResponse replaceAssignees(@PathVariable Long cardId, @Valid @RequestBody AssigneeIdsRequest request) {
        return collaborationService.replaceAssignees(cardId, request, SecurityUtils.requireUserId());
    }
}
