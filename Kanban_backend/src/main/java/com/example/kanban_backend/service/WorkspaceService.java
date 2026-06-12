package com.example.kanban_backend.service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.kanban_backend.domain.User;
import com.example.kanban_backend.domain.Workspace;
import com.example.kanban_backend.domain.WorkspaceMember;
import com.example.kanban_backend.domain.WorkspaceMemberId;
import com.example.kanban_backend.domain.WorkspaceRole;
import com.example.kanban_backend.exception.ConflictException;
import com.example.kanban_backend.exception.ForbiddenException;
import com.example.kanban_backend.exception.ResourceNotFoundException;
import com.example.kanban_backend.mapper.AppDtoMapper;
import com.example.kanban_backend.repository.UserRepository;
import com.example.kanban_backend.repository.WorkspaceMemberRepository;
import com.example.kanban_backend.repository.WorkspaceRepository;
import com.example.kanban_backend.dto.stats.BoardStatsResponse;
import com.example.kanban_backend.dto.workspace.WorkspaceCreateRequest;
import com.example.kanban_backend.dto.workspace.WorkspaceMemberInviteRequest;
import com.example.kanban_backend.dto.workspace.WorkspaceMemberResponse;
import com.example.kanban_backend.dto.workspace.WorkspaceMemberRoleRequest;
import com.example.kanban_backend.dto.workspace.WorkspaceResponse;
import com.example.kanban_backend.dto.workspace.WorkspaceUpdateRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final UserRepository userRepository;
    private final AccessService accessService;
    private final AppDtoMapper appDtoMapper;
    private final BoardStatsService boardStatsService;

    @Transactional(readOnly = true)
    public List<WorkspaceResponse> listMine(Long userId) {
        return workspaceRepository.findAllForUser(userId).stream()
                .map(appDtoMapper::toWorkspace)
                .collect(Collectors.toList());
    }

    @Transactional
    public WorkspaceResponse create(WorkspaceCreateRequest request, Long ownerUserId) {
        User owner = userRepository.findById(ownerUserId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Workspace workspace = Workspace.builder()
                .name(request.name())
                .owner(owner)
                .build();
        workspace = workspaceRepository.save(workspace);
        WorkspaceMemberId ownerMemberId = new WorkspaceMemberId(workspace.getId(), owner.getId());
        WorkspaceMember ownerMember = WorkspaceMember.builder()
                .id(ownerMemberId)
                .workspace(workspace)
                .user(owner)
                .role(WorkspaceRole.ADMIN)
                .build();
        workspaceMemberRepository.save(ownerMember);
        return appDtoMapper.toWorkspace(workspace);
    }

    @Transactional(readOnly = true)
    public WorkspaceResponse get(Long workspaceId, Long userId) {
        accessService.requireWorkspaceMember(workspaceId, userId);
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));
        return appDtoMapper.toWorkspace(workspace);
    }

    @Transactional
    public WorkspaceResponse update(Long workspaceId, WorkspaceUpdateRequest request, Long userId) {
        accessService.requireWorkspaceAdmin(workspaceId, userId);
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));
        workspace.setName(request.name());
        return appDtoMapper.toWorkspace(workspace);
    }

    @Transactional
    public void delete(Long workspaceId, Long userId) {
        Workspace workspace = accessService.requireWorkspaceMember(workspaceId, userId);
        if (!workspace.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Only workspace owner can delete workspace");
        }
        workspaceRepository.delete(workspace);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceMemberResponse> listMembers(Long workspaceId, Long userId) {
        accessService.requireWorkspaceMember(workspaceId, userId);
        return workspaceMemberRepository.findByWorkspaceId(workspaceId).stream()
                .map(m -> new WorkspaceMemberResponse(
                        m.getUser().getId(),
                        m.getUser().getEmail(),
                        m.getUser().getDisplayName(),
                        m.getRole()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public WorkspaceMemberResponse invite(Long workspaceId, WorkspaceMemberInviteRequest request, Long actorUserId) {
        accessService.requireWorkspaceAdmin(workspaceId, actorUserId);
        User invitee = userRepository.findByEmailIgnoreCase(request.email().trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User with this email not found"));
        if (workspaceMemberRepository.existsByWorkspaceIdAndUserId(workspaceId, invitee.getId())) {
            throw new ConflictException("User already a member");
        }
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));
        WorkspaceMemberId id = new WorkspaceMemberId(workspaceId, invitee.getId());
        WorkspaceMember member = WorkspaceMember.builder()
                .id(id)
                .workspace(workspace)
                .user(invitee)
                .role(request.role() == null ? WorkspaceRole.MEMBER : request.role())
                .build();
        workspaceMemberRepository.save(member);
        return new WorkspaceMemberResponse(invitee.getId(), invitee.getEmail(), invitee.getDisplayName(), member.getRole());
    }

    @Transactional
    public WorkspaceMemberResponse updateMemberRole(Long workspaceId, Long targetUserId, WorkspaceMemberRoleRequest request, Long actorUserId) {
        accessService.requireWorkspaceAdmin(workspaceId, actorUserId);
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));
        if (workspace.getOwner().getId().equals(targetUserId) && request.role() != WorkspaceRole.ADMIN) {
            throw new ForbiddenException("Cannot change workspace owner role");
        }
        WorkspaceMember member = workspaceMemberRepository.findByWorkspaceIdAndUserId(workspaceId, targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        member.setRole(request.role());
        return new WorkspaceMemberResponse(targetUserId, member.getUser().getEmail(), member.getUser().getDisplayName(), member.getRole());
    }

    @Transactional
    public void removeMember(Long workspaceId, Long targetUserId, Long actorUserId) {
        accessService.requireWorkspaceAdmin(workspaceId, actorUserId);
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found"));
        if (workspace.getOwner().getId().equals(targetUserId)) {
            throw new ForbiddenException("Cannot remove workspace owner");
        }
        workspaceMemberRepository.deleteByWorkspaceIdAndUserId(workspaceId, targetUserId);
    }

    @Transactional(readOnly = true)
    public BoardStatsResponse workspaceStats(Long workspaceId, Instant from, Instant to, Long userId) {
        accessService.requireWorkspaceMember(workspaceId, userId);
        return boardStatsService.forWorkspace(workspaceId, from, to);
    }
}
