package com.example.kanban_backend.security;

import org.springframework.security.core.context.SecurityContextHolder;

import com.example.kanban_backend.exception.ForbiddenException;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long requireUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUserPrincipal principal)) {
            throw new ForbiddenException("Authentication required");
        }
        return principal.id();
    }
}
