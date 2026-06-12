package com.example.kanban_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.kanban_backend.domain.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByCardIdOrderByCreatedAtAsc(Long cardId);

    Optional<Comment> findByIdAndCardId(Long id, Long cardId);
}
