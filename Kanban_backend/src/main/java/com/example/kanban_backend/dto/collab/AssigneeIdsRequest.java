package com.example.kanban_backend.dto.collab;

import java.util.List;

public record AssigneeIdsRequest(List<Long> userIds) {
}
