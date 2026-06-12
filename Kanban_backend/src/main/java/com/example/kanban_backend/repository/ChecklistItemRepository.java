package com.example.kanban_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.kanban_backend.domain.ChecklistItem;

public interface ChecklistItemRepository extends JpaRepository<ChecklistItem, Long> {

    List<ChecklistItem> findByCardIdOrderByPositionAsc(Long cardId);

    Optional<ChecklistItem> findByIdAndCardId(Long id, Long cardId);
}
