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
import com.example.kanban_backend.domain.Card;
import com.example.kanban_backend.domain.CardAssignee;
import com.example.kanban_backend.domain.CardAssigneeId;
import com.example.kanban_backend.domain.CardLabel;
import com.example.kanban_backend.domain.CardLabelId;
import com.example.kanban_backend.domain.ChecklistItem;
import com.example.kanban_backend.domain.Comment;
import com.example.kanban_backend.domain.Label;
import com.example.kanban_backend.domain.User;
import com.example.kanban_backend.exception.ConflictException;
import com.example.kanban_backend.exception.ForbiddenException;
import com.example.kanban_backend.exception.ResourceNotFoundException;
import com.example.kanban_backend.mapper.CardViewMapper;
import com.example.kanban_backend.repository.CardAssigneeRepository;
import com.example.kanban_backend.repository.CardLabelRepository;
import com.example.kanban_backend.repository.CardRepository;
import com.example.kanban_backend.repository.ChecklistItemRepository;
import com.example.kanban_backend.repository.CommentRepository;
import com.example.kanban_backend.repository.LabelRepository;
import com.example.kanban_backend.repository.UserRepository;
import com.example.kanban_backend.dto.card.CardResponse;
import com.example.kanban_backend.dto.collab.AssigneeIdsRequest;
import com.example.kanban_backend.dto.collab.ChecklistItemRequest;
import com.example.kanban_backend.dto.collab.ChecklistItemResponse;
import com.example.kanban_backend.dto.collab.CommentCreateRequest;
import com.example.kanban_backend.dto.collab.CommentResponse;
import com.example.kanban_backend.dto.collab.CommentUpdateRequest;
import com.example.kanban_backend.dto.collab.LabelRequest;
import com.example.kanban_backend.dto.collab.LabelResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CollaborationService {

    private static final double STEP = 1024.0;

    private final CardRepository cardRepository;
    private final CommentRepository commentRepository;
    private final ChecklistItemRepository checklistItemRepository;
    private final LabelRepository labelRepository;
    private final CardLabelRepository cardLabelRepository;
    private final CardAssigneeRepository cardAssigneeRepository;
    private final UserRepository userRepository;
    private final AccessService accessService;
    private final CardService cardService;
    private final ActivityService activityService;
    private final CardViewMapper cardViewMapper;

    @Transactional
    public CommentResponse addComment(Long cardId, CommentCreateRequest request, Long userId) {
        Card card = loadCard(cardId, userId);
        Board board = card.getBoardList().getBoard();
        User author = userRepository.getReferenceById(userId);
        Comment comment = Comment.builder()
                .card(card)
                .author(author)
                .body(request.body())
                .build();
        comment = commentRepository.save(comment);
        activityService.record(board, card, userId, ActivityType.COMMENT_ADDED, Map.of("commentId", comment.getId()));
        return toCommentResponse(comment);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> listComments(Long cardId, Long userId) {
        loadCard(cardId, userId);
        return commentRepository.findByCardIdOrderByCreatedAtAsc(cardId).stream()
                .map(this::toCommentResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CommentResponse updateComment(Long commentId, CommentUpdateRequest request, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        Card card = comment.getCard();
        accessService.requireBoardMember(card.getBoardList().getBoard().getId(), userId);
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException("Only author can edit comment");
        }
        comment.setBody(request.body());
        activityService.record(card.getBoardList().getBoard(), card, userId, ActivityType.COMMENT_UPDATED, Map.of("commentId", commentId));
        return toCommentResponse(comment);
    }

    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        Card card = comment.getCard();
        Board board = card.getBoardList().getBoard();
        accessService.requireBoardMember(board.getId(), userId);
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException("Only author can delete comment");
        }
        commentRepository.delete(comment);
        activityService.record(board, card, userId, ActivityType.COMMENT_DELETED, Map.of("commentId", commentId));
    }

    @Transactional(readOnly = true)
    public List<ChecklistItemResponse> listChecklist(Long cardId, Long userId) {
        loadCard(cardId, userId);
        return checklistItemRepository.findByCardIdOrderByPositionAsc(cardId).stream()
                .map(this::toChecklistResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ChecklistItemResponse addChecklistItem(Long cardId, ChecklistItemRequest request, Long userId) {
        Card card = loadCard(cardId, userId);
        Board board = card.getBoardList().getBoard();
        double pos = checklistItemRepository.findByCardIdOrderByPositionAsc(cardId).stream()
                .mapToDouble(ChecklistItem::getPosition)
                .max()
                .orElse(0) + STEP;
        ChecklistItem item = ChecklistItem.builder()
                .card(card)
                .title(request.title())
                .done(request.done())
                .position(pos)
                .build();
        item = checklistItemRepository.save(item);
        activityService.record(board, card, userId, ActivityType.CHECKLIST_ITEM_CREATED, Map.of("itemId", item.getId()));
        return toChecklistResponse(item);
    }

    @Transactional
    public ChecklistItemResponse updateChecklistItem(Long itemId, ChecklistItemRequest request, Long userId) {
        ChecklistItem item = checklistItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Checklist item not found"));
        Card card = item.getCard();
        accessService.requireBoardMember(card.getBoardList().getBoard().getId(), userId);
        item.setTitle(request.title());
        item.setDone(request.done());
        activityService.record(card.getBoardList().getBoard(), card, userId, ActivityType.CHECKLIST_ITEM_UPDATED, Map.of("itemId", itemId));
        return toChecklistResponse(item);
    }

    @Transactional
    public void deleteChecklistItem(Long itemId, Long userId) {
        ChecklistItem item = checklistItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Checklist item not found"));
        Card card = item.getCard();
        Board board = card.getBoardList().getBoard();
        accessService.requireBoardMember(board.getId(), userId);
        checklistItemRepository.delete(item);
        activityService.record(board, card, userId, ActivityType.CHECKLIST_ITEM_DELETED, Map.of("itemId", itemId));
    }

    @Transactional(readOnly = true)
    public List<LabelResponse> listLabels(Long boardId, Long userId) {
        accessService.requireBoardMember(boardId, userId);
        return labelRepository.findByBoardIdOrderByNameAsc(boardId).stream()
                .map(l -> new LabelResponse(l.getId(), l.getBoard().getId(), l.getName(), l.getColor()))
                .collect(Collectors.toList());
    }

    @Transactional
    public LabelResponse createLabel(Long boardId, LabelRequest request, Long userId) {
        Board board = accessService.requireBoardMember(boardId, userId);
        Label label = Label.builder()
                .board(board)
                .name(request.name())
                .color(request.color())
                .build();
        label = labelRepository.save(label);
        return new LabelResponse(label.getId(), board.getId(), label.getName(), label.getColor());
    }

    @Transactional
    public LabelResponse updateLabel(Long labelId, LabelRequest request, Long userId) {
        Label label = labelRepository.findById(labelId)
                .orElseThrow(() -> new ResourceNotFoundException("Label not found"));
        accessService.requireBoardMember(label.getBoard().getId(), userId);
        label.setName(request.name());
        label.setColor(request.color());
        return new LabelResponse(label.getId(), label.getBoard().getId(), label.getName(), label.getColor());
    }

    @Transactional
    public void deleteLabel(Long labelId, Long userId) {
        Label label = labelRepository.findById(labelId)
                .orElseThrow(() -> new ResourceNotFoundException("Label not found"));
        accessService.requireBoardMember(label.getBoard().getId(), userId);
        labelRepository.delete(label);
    }

    @Transactional
    public CardResponse addLabelToCard(Long cardId, Long labelId, Long userId) {
        Card card = loadCard(cardId, userId);
        Label label = labelRepository.findById(labelId)
                .orElseThrow(() -> new ResourceNotFoundException("Label not found"));
        if (!label.getBoard().getId().equals(card.getBoardList().getBoard().getId())) {
            throw new ConflictException("Label belongs to a different board");
        }
        CardLabelId id = new CardLabelId(cardId, labelId);
        if (cardLabelRepository.existsById(id)) {
            throw new ConflictException("Label already on card");
        }
        CardLabel cl = CardLabel.builder().id(id).card(card).label(label).build();
        cardLabelRepository.save(cl);
        activityService.record(card.getBoardList().getBoard(), card, userId, ActivityType.LABEL_ASSIGNED, Map.of("labelId", labelId));
        card = cardRepository.findById(cardId).orElseThrow();
        cardService.touchCollections(card);
        return cardViewMapper.toResponse(card);
    }

    @Transactional
    public CardResponse removeLabelFromCard(Long cardId, Long labelId, Long userId) {
        Card card = loadCard(cardId, userId);
        cardLabelRepository.deleteByCardIdAndLabelId(cardId, labelId);
        activityService.record(card.getBoardList().getBoard(), card, userId, ActivityType.LABEL_REMOVED, Map.of("labelId", labelId));
        card = cardRepository.findById(cardId).orElseThrow();
        card.getAssignees().forEach(a -> a.getUser().getId());
        card.getCardLabels().forEach(cl -> cl.getLabel().getId());
        return cardViewMapper.toResponse(card);
    }

    @Transactional
    public CardResponse replaceAssignees(Long cardId, AssigneeIdsRequest request, Long userId) {
        Card card = loadCard(cardId, userId);
        Board board = card.getBoardList().getBoard();
        Long workspaceId = board.getWorkspace().getId();
        Set<Long> ids = request.userIds() == null ? Set.of() : new HashSet<>(request.userIds());
        cardService.assertAssigneesInWorkspace(workspaceId, ids);
        card.getAssignees().clear();
        for (Long uid : ids) {
            CardAssigneeId aid = new CardAssigneeId(cardId, uid);
            CardAssignee ca = CardAssignee.builder()
                    .id(aid)
                    .card(card)
                    .user(userRepository.getReferenceById(uid))
                    .build();
            card.getAssignees().add(ca);
        }
        card = cardRepository.save(card);
        activityService.record(board, card, userId, ActivityType.ASSIGNEE_ADDED, Map.of("userIds", new java.util.ArrayList<>(ids)));
        card.getAssignees().forEach(a -> a.getUser().getId());
        card.getCardLabels().forEach(cl -> cl.getLabel().getId());
        return cardViewMapper.toResponse(card);
    }

    private Card loadCard(Long cardId, Long userId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
        accessService.requireBoardMember(card.getBoardList().getBoard().getId(), userId);
        return card;
    }

    private CommentResponse toCommentResponse(Comment c) {
        return new CommentResponse(c.getId(), c.getCard().getId(), c.getAuthor().getId(), c.getBody(), c.getCreatedAt());
    }

    private ChecklistItemResponse toChecklistResponse(ChecklistItem i) {
        return new ChecklistItemResponse(i.getId(), i.getCard().getId(), i.getTitle(), i.isDone(), i.getPosition());
    }
}
