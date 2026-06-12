package com.example.kanban_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.kanban_backend.exception.ResourceNotFoundException;
import com.example.kanban_backend.mapper.AppDtoMapper;
import com.example.kanban_backend.repository.UserRepository;
import com.example.kanban_backend.security.SecurityUtils;
import com.example.kanban_backend.dto.user.UserResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final UserRepository userRepository;
    private final AppDtoMapper appDtoMapper;

    @GetMapping
    public UserResponse me() {
        Long id = SecurityUtils.requireUserId();
        return userRepository.findById(id)
                .map(appDtoMapper::toUser)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
