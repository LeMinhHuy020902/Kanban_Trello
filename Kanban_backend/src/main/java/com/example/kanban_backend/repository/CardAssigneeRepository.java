package com.example.kanban_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.kanban_backend.domain.CardAssignee;
import com.example.kanban_backend.domain.CardAssigneeId;

public interface CardAssigneeRepository extends JpaRepository<CardAssignee, CardAssigneeId> {

    Optional<CardAssignee> findByCardIdAndUserId(Long cardId, Long userId);

    void deleteByCardIdAndUserId(Long cardId, Long userId);
}
