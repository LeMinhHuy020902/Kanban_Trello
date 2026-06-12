package com.example.kanban_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.kanban_backend.domain.BoardList;

public interface BoardListRepository extends JpaRepository<BoardList, Long> {

    List<BoardList> findByBoardIdOrderByPositionAsc(Long boardId);

    Optional<BoardList> findByIdAndBoardId(Long id, Long boardId);
}
