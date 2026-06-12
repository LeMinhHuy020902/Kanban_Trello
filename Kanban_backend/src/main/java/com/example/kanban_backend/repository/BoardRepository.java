package com.example.kanban_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.kanban_backend.domain.Board;

public interface BoardRepository extends JpaRepository<Board, Long> {

    List<Board> findByWorkspaceIdOrderByCreatedAtAsc(Long workspaceId);
}
