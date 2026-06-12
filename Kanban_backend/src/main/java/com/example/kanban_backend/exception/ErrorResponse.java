package com.example.kanban_backend.exception;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String code,
        String message,
        List<String> details,
        String traceId
) {
    public static ErrorResponse of(ErrorCode code, String message, List<String> details, String traceId) {
        return new ErrorResponse(code.name(), message, details, traceId);
    }
}
