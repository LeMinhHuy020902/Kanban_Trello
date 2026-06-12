package com.example.kanban_backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.kanban_backend.domain.Activity;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    Page<Activity> findByBoardIdOrderByCreatedAtDesc(Long boardId, Pageable pageable);

    Page<Activity> findByCardIdOrderByCreatedAtDesc(Long cardId, Pageable pageable);
}
