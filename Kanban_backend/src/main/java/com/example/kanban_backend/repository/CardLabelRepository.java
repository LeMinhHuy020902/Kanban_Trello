package com.example.kanban_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.kanban_backend.domain.CardLabel;
import com.example.kanban_backend.domain.CardLabelId;

public interface CardLabelRepository extends JpaRepository<CardLabel, CardLabelId> {

    Optional<CardLabel> findByCardIdAndLabelId(Long cardId, Long labelId);

    void deleteByCardIdAndLabelId(Long cardId, Long labelId);
}
