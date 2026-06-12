package com.example.kanban_backend.dto.workspace;

import com.example.kanban_backend.domain.WorkspaceRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record WorkspaceMemberInviteRequest(
        @NotBlank @Email String email,
        WorkspaceRole role
) {
}
