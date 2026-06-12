package com.example.kanban_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.kanban_backend.domain.Board;
import com.example.kanban_backend.domain.Workspace;
import com.example.kanban_backend.domain.WorkspaceMember;
import com.example.kanban_backend.domain.WorkspaceRole;
import com.example.kanban_backend.exception.ForbiddenException;
import com.example.kanban_backend.exception.ResourceNotFoundException;
import com.example.kanban_backend.repository.BoardRepository;
import com.example.kanban_backend.repository.WorkspaceMemberRepository;
import com.example.kanban_backend.repository.WorkspaceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccessService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final BoardRepository boardRepository;

    @Transactional(readOnly = true)
    public Workspace requireWorkspaceMember(Long workspaceId, Long userId) {
        if (!workspaceMemberRepository.existsByWorkspaceIdAndUserId(workspaceId, userId)) {
            throw new ForbiddenException("Not a workspace member");
        }
        return workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));
    }

    @Transactional(readOnly = true)
    public void requireWorkspaceAdmin(Long workspaceId, Long userId) {
        WorkspaceMember member = workspaceMemberRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
                .orElseThrow(() -> new ForbiddenException("Not a workspace member"));
        if (member.getRole() != WorkspaceRole.ADMIN) {
            throw new ForbiddenException("Workspace admin role required");
        }
    }

    @Transactional(readOnly = true)
    public Board requireBoardMember(Long boardId, Long userId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found"));
        requireWorkspaceMember(board.getWorkspace().getId(), userId);
        return board;
    }
}
