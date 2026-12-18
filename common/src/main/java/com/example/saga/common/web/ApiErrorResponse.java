package com.example.saga.common.web;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors,
        Instant timestamp
) {
    public static ApiErrorResponse of(int status, String error, String message) {
        return new ApiErrorResponse(status, error, message, Map.of(), Instant.now());
    }

    public static ApiErrorResponse ofValidation(int status, String message, Map<String, String> fieldErrors) {
        return new ApiErrorResponse(status, "Validation Failed", message, fieldErrors, Instant.now());
    }
}
