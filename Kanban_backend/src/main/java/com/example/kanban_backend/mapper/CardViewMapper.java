package com.example.kanban_backend.mapper;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.example.kanban_backend.domain.Card;
import com.example.kanban_backend.dto.card.CardResponse;

@Component
public class CardViewMapper {

    public CardResponse toResponse(Card card) {
        return new CardResponse(
                card.getId(),
                card.getBoardList().getBoard().getId(),
                card.getBoardList().getId(),
                card.getTitle(),
                card.getDescription(),
                card.getDueDate(),
                card.getPosition(),
                card.getStatus(),
                card.getCompletedAt(),
                card.getCompletedBy() != null ? card.getCompletedBy().getId() : null,
                card.getAssignees().stream()
                        .map(a -> a.getUser().getId())
                        .collect(Collectors.toSet()),
                card.getCardLabels().stream()
                        .map(cl -> cl.getLabel().getId())
                        .collect(Collectors.toSet())
        );
    }
}
