package com.chakray.techtest.presentation.exception;

public record ErrorResponse(
        String timestamp,
        int status,
        String error,
        String message,
        String path) {
}
