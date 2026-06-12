package com.example.kanban_backend.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.kanban_backend.domain.Activity;
import com.example.kanban_backend.domain.ActivityType;
import com.example.kanban_backend.domain.Board;
import com.example.kanban_backend.domain.Card;
import com.example.kanban_backend.domain.User;
import com.example.kanban_backend.repository.ActivityRepository;
import com.example.kanban_backend.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void record(Board board, Card card, Long actorUserId, ActivityType type, Map<String, Object> payload) {
        User actor = userRepository.getReferenceById(actorUserId);
        String json = null;
        if (payload != null && !payload.isEmpty()) {
            try {
                json = objectMapper.writeValueAsString(payload);
            } catch (JsonProcessingException e) {
                json = "{}";
            }
        }
        Activity activity = Activity.builder()
                .board(board)
                .card(card)
                .actor(actor)
                .type(type)
                .payloadJson(json)
                .build();
        activityRepository.save(activity);
    }
}
