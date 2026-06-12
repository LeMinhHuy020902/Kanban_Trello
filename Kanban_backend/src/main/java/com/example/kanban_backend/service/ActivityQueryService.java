package com.example.kanban_backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.kanban_backend.domain.Activity;
import com.example.kanban_backend.domain.Card;
import com.example.kanban_backend.exception.ResourceNotFoundException;
import com.example.kanban_backend.repository.ActivityRepository;
import com.example.kanban_backend.repository.CardRepository;
import com.example.kanban_backend.dto.activity.ActivityResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ActivityQueryService {

    private final ActivityRepository activityRepository;
    private final CardRepository cardRepository;
    private final AccessService accessService;

    @Transactional(readOnly = true)
    public Page<ActivityResponse> pageForBoard(Long boardId, Long userId, Pageable pageable) {
        accessService.requireBoardMember(boardId, userId);
        return activityRepository.findByBoardIdOrderByCreatedAtDesc(boardId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ActivityResponse> pageForCard(Long cardId, Long userId, Pageable pageable) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
        accessService.requireBoardMember(card.getBoardList().getBoard().getId(), userId);
        return activityRepository.findByCardIdOrderByCreatedAtDesc(cardId, pageable)
                .map(this::toResponse);
    }

    private ActivityResponse toResponse(Activity a) {
        return new ActivityResponse(
                a.getId(),
                a.getBoard().getId(),
                a.getCard() != null ? a.getCard().getId() : null,
                a.getActor().getId(),
                a.getType(),
                a.getPayloadJson(),
                a.getCreatedAt()
        );
    }
}
