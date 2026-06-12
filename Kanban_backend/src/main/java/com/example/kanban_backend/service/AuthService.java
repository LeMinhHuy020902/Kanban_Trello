package com.example.kanban_backend.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.kanban_backend.domain.User;
import com.example.kanban_backend.exception.ConflictException;
import com.example.kanban_backend.exception.ResourceNotFoundException;
import com.example.kanban_backend.repository.UserRepository;
import com.example.kanban_backend.security.AppUserPrincipal;
import com.example.kanban_backend.security.JwtService;
import com.example.kanban_backend.dto.auth.LoginRequest;
import com.example.kanban_backend.dto.auth.RegisterRequest;
import com.example.kanban_backend.dto.auth.TokenResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Email already registered");
        }
        User user = User.builder()
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .displayName(request.displayName())
                .build();
        userRepository.save(user);
        return new TokenResponse(jwtService.generateToken(user.getId(), user.getEmail()));
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
        );
        AppUserPrincipal principal = (AppUserPrincipal) auth.getPrincipal();
        User user = userRepository.findById(principal.id())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return new TokenResponse(jwtService.generateToken(user.getId(), user.getEmail()));
    }
}
