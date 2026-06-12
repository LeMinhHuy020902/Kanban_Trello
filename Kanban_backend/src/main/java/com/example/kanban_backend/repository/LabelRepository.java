package com.example.kanban_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.kanban_backend.domain.Label;

public interface LabelRepository extends JpaRepository<Label, Long> {

    List<Label> findByBoardIdOrderByNameAsc(Long boardId);
}
