package com.example.kanban_backend.specification;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.data.jpa.domain.Specification;

import com.example.kanban_backend.domain.Card;
import com.example.kanban_backend.domain.CardStatus;
import com.example.kanban_backend.domain.DueDateStatus;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;

public final class CardSpecifications {

    private CardSpecifications() {
    }

    public static Specification<Card> distinct() {
        return (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            return cb.conjunction();
        };
    }

    public static Specification<Card> onBoard(Long boardId) {
        return (root, query, cb) -> cb.equal(
                root.join("boardList", JoinType.INNER).join("board", JoinType.INNER).get("id"),
                boardId
        );
    }

    public static Specification<Card> assigneeUserId(Long userId) {
        return (root, query, cb) -> {
            Join<Object, Object> assignees = root.join("assignees", JoinType.INNER);
            return cb.equal(assignees.get("user").get("id"), userId);
        };
    }

    public static Specification<Card> hasLabelId(Long labelId) {
        return (root, query, cb) -> {
            Join<Object, Object> cl = root.join("cardLabels", JoinType.INNER);
            return cb.equal(cl.get("label").get("id"), labelId);
        };
    }

    public static Specification<Card> keyword(String q) {
        if (q == null || q.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String pattern = "%" + q.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), pattern),
                cb.like(cb.lower(root.get("description")), pattern)
        );
    }

    public static Specification<Card> dueStatus(DueDateStatus status) {
        if (status == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        Instant now = Instant.now();
        return (root, query, cb) -> switch (status) {
            case OVERDUE -> cb.and(
                    cb.isNotNull(root.get("dueDate")),
                    cb.lessThan(root.get("dueDate"), now),
                    cb.equal(root.get("status"), CardStatus.OPEN)
            );
            case DUE_SOON -> {
                Instant week = now.plus(7, ChronoUnit.DAYS);
                yield cb.and(
                        cb.isNotNull(root.get("dueDate")),
                        cb.greaterThanOrEqualTo(root.get("dueDate"), now),
                        cb.lessThanOrEqualTo(root.get("dueDate"), week),
                        cb.equal(root.get("status"), CardStatus.OPEN)
                );
            }
        };
    }
}
