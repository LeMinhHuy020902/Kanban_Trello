package com.example.kanban_backend.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.kanban_backend.security.SecurityUtils;
import com.example.kanban_backend.service.WorkspaceService;
import com.example.kanban_backend.dto.stats.BoardStatsResponse;
import com.example.kanban_backend.dto.workspace.WorkspaceCreateRequest;
import com.example.kanban_backend.dto.workspace.WorkspaceMemberInviteRequest;
import com.example.kanban_backend.dto.workspace.WorkspaceMemberResponse;
import com.example.kanban_backend.dto.workspace.WorkspaceMemberRoleRequest;
import com.example.kanban_backend.dto.workspace.WorkspaceResponse;
import com.example.kanban_backend.dto.workspace.WorkspaceUpdateRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @GetMapping
    public List<WorkspaceResponse> list() {
        return workspaceService.listMine(SecurityUtils.requireUserId());
    }

    @PostMapping
    public WorkspaceResponse create(@Valid @RequestBody WorkspaceCreateRequest request) {
        return workspaceService.create(request, SecurityUtils.requireUserId());
    }

    @GetMapping("/{workspaceId}")
    public WorkspaceResponse get(@PathVariable Long workspaceId) {
        return workspaceService.get(workspaceId, SecurityUtils.requireUserId());
    }

    @PatchMapping("/{workspaceId}")
    public WorkspaceResponse update(@PathVariable Long workspaceId, @Valid @RequestBody WorkspaceUpdateRequest request) {
        return workspaceService.update(workspaceId, request, SecurityUtils.requireUserId());
    }

    @DeleteMapping("/{workspaceId}")
    public void delete(@PathVariable Long workspaceId) {
        workspaceService.delete(workspaceId, SecurityUtils.requireUserId());
    }

    @GetMapping("/{workspaceId}/members")
    public List<WorkspaceMemberResponse> members(@PathVariable Long workspaceId) {
        return workspaceService.listMembers(workspaceId, SecurityUtils.requireUserId());
    }

    @PostMapping("/{workspaceId}/members")
    public WorkspaceMemberResponse invite(@PathVariable Long workspaceId, @Valid @RequestBody WorkspaceMemberInviteRequest request) {
        return workspaceService.invite(workspaceId, request, SecurityUtils.requireUserId());
    }

    @PatchMapping("/{workspaceId}/members/{userId}")
    public WorkspaceMemberResponse patchMember(
            @PathVariable Long workspaceId,
            @PathVariable Long userId,
            @Valid @RequestBody WorkspaceMemberRoleRequest request
    ) {
        return workspaceService.updateMemberRole(workspaceId, userId, request, SecurityUtils.requireUserId());
    }

    @DeleteMapping("/{workspaceId}/members/{userId}")
    public void removeMember(@PathVariable Long workspaceId, @PathVariable Long userId) {
        workspaceService.removeMember(workspaceId, userId, SecurityUtils.requireUserId());
    }

    @GetMapping("/{workspaceId}/stats")
    public BoardStatsResponse stats(
            @PathVariable Long workspaceId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return workspaceService.workspaceStats(workspaceId, from, to, SecurityUtils.requireUserId());
    }
}
