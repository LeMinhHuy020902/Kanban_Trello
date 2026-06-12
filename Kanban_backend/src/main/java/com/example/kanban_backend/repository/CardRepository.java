package com.example.kanban_backend.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.kanban_backend.domain.Card;

public interface CardRepository extends JpaRepository<Card, Long>, JpaSpecificationExecutor<Card> {

    List<Card> findByBoardListIdOrderByPositionAsc(Long boardListId);

    Optional<Card> findByIdAndBoardListBoardId(Long id, Long boardId);

    @Query("""
            select c from Card c
            join fetch c.boardList bl
            join fetch bl.board b
            where b.id = :boardId
            """)
    List<Card> findAllByBoardId(@Param("boardId") Long boardId);

    @Query(value = """
            select date_trunc('week', c.completed_at) as week_start,
                   c.completed_by_user_id as user_id,
                   count(*) as cnt
            from cards c
            join board_lists bl on c.board_list_id = bl.id
            join boards b on bl.board_id = b.id
            where b.id = :boardId
              and c.status = 'DONE'
              and c.completed_at is not null
              and c.completed_at >= :from
              and c.completed_at < :to
            group by date_trunc('week', c.completed_at), c.completed_by_user_id
            order by week_start
            """, nativeQuery = true)
    List<WeeklyCompletionProjection> aggregateCompletedByBoard(
            @Param("boardId") Long boardId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query(value = """
            select date_trunc('week', c.completed_at) as week_start,
                   c.completed_by_user_id as user_id,
                   count(*) as cnt
            from cards c
            join board_lists bl on c.board_list_id = bl.id
            join boards b on bl.board_id = b.id
            where b.workspace_id = :workspaceId
              and c.status = 'DONE'
              and c.completed_at is not null
              and c.completed_at >= :from
              and c.completed_at < :to
            group by date_trunc('week', c.completed_at), c.completed_by_user_id
            order by week_start
            """, nativeQuery = true)
    List<WeeklyCompletionProjection> aggregateCompletedByWorkspace(
            @Param("workspaceId") Long workspaceId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    interface WeeklyCompletionProjection {
        java.sql.Timestamp getWeekStart();

        Long getUserId();

        Long getCnt();
    }
}
