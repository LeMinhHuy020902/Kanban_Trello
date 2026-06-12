package com.example.kanban_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.kanban_backend.domain.Workspace;

public interface WorkspaceRepository extends JpaRepository<Workspace, Long> {

    @Query("select distinct w from Workspace w join w.members m where m.user.id = :userId")
    List<Workspace> findAllForUser(@Param("userId") Long userId);
}
