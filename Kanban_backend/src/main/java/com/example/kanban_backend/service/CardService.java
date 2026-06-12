package com.example.kanban_backend.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.kanban_backend.domain.ActivityType;
import com.example.kanban_backend.domain.Board;
import com.example.kanban_backend.domain.BoardList;
import com.example.kanban_backend.domain.Card;
import com.example.kanban_backend.domain.CardStatus;
import com.example.kanban_backend.domain.DueDateStatus;
import com.example.kanban_backend.domain.User;
import com.example.kanban_backend.exception.ForbiddenException;
import com.example.kanban_backend.exception.ResourceNotFoundException;
import com.example.kanban_backend.mapper.CardViewMapper;
import com.example.kanban_backend.repository.BoardListRepository;
import com.example.kanban_backend.repository.CardRepository;
import com.example.kanban_backend.repository.UserRepository;
import com.example.kanban_backend.repository.WorkspaceMemberRepository;
import com.example.kanban_backend.specification.CardSpecifications;
import com.example.kanban_backend.dto.card.CardCreateRequest;
import com.example.kanban_backend.dto.card.CardMoveRequest;
import com.example.kanban_backend.dto.card.CardResponse;
import com.example.kanban_backend.dto.card.CardUpdateRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CardService {

    private static final double STEP = 1024.0;
    private static final double MIN_GAP = 1e-3;

    private final CardRepository cardRepository;
    private final BoardListRepository boardListRepository;
    private final AccessService accessService;
    private final CardViewMapper cardViewMapper;
    private final ActivityService activityService;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<CardResponse> filter(
            Long boardId,
            Long userId,
            Long assigneeId,
            Long labelId,
            String q,
            DueDateStatus dueStatus
    ) {
        accessService.requireBoardMember(boardId, userId);
        Specification<Card> spec = Specification.where(CardSpecifications.distinct())
                .and(CardSpecifications.onBoard(boardId));
        if (assigneeId != null) {
            spec = spec.and(CardSpecifications.assigneeUserId(assigneeId));
        }
        if (labelId != null) {
            spec = spec.and(CardSpecifications.hasLabelId(labelId));
        }
        if (q != null && !q.isBlank()) {
            spec = spec.and(CardSpecifications.keyword(q));
        }
        if (dueStatus != null) {
            spec = spec.and(CardSpecifications.dueStatus(dueStatus));
        }
        return cardRepository.findAll(spec).stream()
                .map(c -> {
                    touchCollections(c);
                    return cardViewMapper.toResponse(c);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public CardResponse create(Long listId, CardCreateRequest request, Long userId) {
        BoardList list = boardListRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("List not found"));
        Board board = list.getBoard();
        accessService.requireBoardMember(board.getId(), userId);
        double pos = nextPosition(listId);
        Card card = Card.builder()
                .boardList(list)
                .title(request.title())
                .description(request.description())
                .dueDate(request.dueDate())
                .position(pos)
                .status(CardStatus.OPEN)
                .build();
        card = cardRepository.save(card);
        activityService.record(board, card, userId, ActivityType.CARD_CREATED, Map.of("title", card.getTitle()));
        touchCollections(card);
        return cardViewMapper.toResponse(card);
    }

    @Transactional(readOnly = true)
    public CardResponse get(Long cardId, Long userId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
        accessService.requireBoardMember(card.getBoardList().getBoard().getId(), userId);
        touchCollections(card);
        return cardViewMapper.toResponse(card);
    }

    @Transactional
    public CardResponse update(Long cardId, CardUpdateRequest request, Long userId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
        Board board = card.getBoardList().getBoard();
        accessService.requireBoardMember(board.getId(), userId);
        card.setTitle(request.title());
        card.setDescription(request.description());
        card.setDueDate(request.dueDate());
        card.setStatus(request.status());
        if (request.status() == CardStatus.DONE) {
            card.setCompletedAt(java.time.Instant.now());
            card.setCompletedBy(userRepository.getReferenceById(userId));
        } else {
            card.setCompletedAt(null);
            card.setCompletedBy(null);
        }
        activityService.record(board, card, userId, ActivityType.CARD_UPDATED, Map.of("cardId", card.getId()));
        touchCollections(card);
        return cardViewMapper.toResponse(card);
    }

    @Transactional
    public void delete(Long cardId, Long userId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
        Board board = card.getBoardList().getBoard();
        accessService.requireBoardMember(board.getId(), userId);
        activityService.record(board, card, userId, ActivityType.CARD_DELETED, Map.of("cardId", cardId));
        cardRepository.delete(card);
    }

    @Transactional
    public CardResponse move(Long boardId, Long cardId, CardMoveRequest request, Long userId) {
        accessService.requireBoardMember(boardId, userId);
        Card card = cardRepository.findByIdAndBoardListBoardId(cardId, boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
        BoardList targetList = boardListRepository.findByIdAndBoardId(request.targetListId(), boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Target list not found"));
        Board board = targetList.getBoard();

        Long oldListId = card.getBoardList().getId();
        List<Card> siblings = new ArrayList<>(cardRepository.findByBoardListIdOrderByPositionAsc(request.targetListId()));
        siblings.removeIf(c -> c.getId().equals(cardId));

        int insertIndex = resolveInsertIndex(siblings, request.beforeCardId(), request.afterCardId());
        double newPos = computePosition(request.targetListId(), siblings, insertIndex);
        card.setBoardList(targetList);
        card.setPosition(newPos);
        cardRepository.saveAndFlush(card);
        if (needsRebalance(request.targetListId())) {
            rebalance(request.targetListId());
            card = cardRepository.findById(cardId).orElseThrow();
        }
        if (!oldListId.equals(request.targetListId()) && needsRebalance(oldListId)) {
            rebalance(oldListId);
        }
        activityService.record(board, card, userId, ActivityType.CARD_MOVED,
                Map.of("targetListId", request.targetListId(), "position", card.getPosition()));
        touchCollections(card);
        return cardViewMapper.toResponse(card);
    }

    public void touchCollections(Card card) {
        card.getAssignees().forEach(a -> a.getUser().getId());
        card.getCardLabels().forEach(cl -> cl.getLabel().getId());
    }

    private double nextPosition(Long listId) {
        return cardRepository.findByBoardListIdOrderByPositionAsc(listId).stream()
                .mapToDouble(Card::getPosition)
                .max()
                .orElse(0) + STEP;
    }

    private int resolveInsertIndex(List<Card> siblings, Long beforeCardId, Long afterCardId) {
        if (beforeCardId == null && afterCardId == null) {
            return siblings.size();
        }
        if (afterCardId != null) {
            int idx = indexOf(siblings, afterCardId);
            if (idx < 0) {
                throw new ResourceNotFoundException("afterCardId not found in target list");
            }
            return idx;
        }
        int j = indexOf(siblings, beforeCardId);
        if (j < 0) {
            throw new ResourceNotFoundException("beforeCardId not found in target list");
        }
        return j + 1;
    }

    private int indexOf(List<Card> siblings, Long cardId) {
        for (int i = 0; i < siblings.size(); i++) {
            if (siblings.get(i).getId().equals(cardId)) {
                return i;
            }
        }
        return -1;
    }

    private double computePosition(Long listId, List<Card> siblings, int insertIndex) {
        if (siblings.isEmpty()) {
            return STEP;
        }
        if (insertIndex == 0) {
            double first = siblings.getFirst().getPosition();
            double candidate = first / 2.0;
            if (candidate < MIN_GAP) {
                rebalance(listId);
                siblings.clear();
                siblings.addAll(cardRepository.findByBoardListIdOrderByPositionAsc(listId));
                return computePosition(listId, siblings, insertIndex);
            }
            return candidate;
        }
        if (insertIndex == siblings.size()) {
            return siblings.getLast().getPosition() + STEP;
        }
        double prev = siblings.get(insertIndex - 1).getPosition();
        double next = siblings.get(insertIndex).getPosition();
        double mid = (prev + next) / 2.0;
        if (next - prev < MIN_GAP || Math.abs(mid - prev) < MIN_GAP || Math.abs(next - mid) < MIN_GAP) {
            rebalance(listId);
            siblings.clear();
            siblings.addAll(cardRepository.findByBoardListIdOrderByPositionAsc(listId));
            return computePosition(listId, siblings, insertIndex);
        }
        return mid;
    }

    private boolean needsRebalance(Long listId) {
        List<Card> cards = cardRepository.findByBoardListIdOrderByPositionAsc(listId);
        for (int i = 1; i < cards.size(); i++) {
            if (cards.get(i).getPosition() - cards.get(i - 1).getPosition() < MIN_GAP) {
                return true;
            }
        }
        return false;
    }

    private void rebalance(Long listId) {
        List<Card> cards = cardRepository.findByBoardListIdOrderByPositionAsc(listId);
        double p = STEP;
        for (Card c : cards) {
            c.setPosition(p);
            p += STEP;
        }
        cardRepository.saveAll(cards);
    }

    public void assertAssigneesInWorkspace(Long workspaceId, Iterable<Long> userIds) {
        for (Long uid : userIds) {
            if (!workspaceMemberRepository.existsByWorkspaceIdAndUserId(workspaceId, uid)) {
                throw new ForbiddenException("Assignee must be workspace member: " + uid);
            }
        }
    }

    public User getUserRef(Long id) {
        return userRepository.getReferenceById(id);
    }
}
