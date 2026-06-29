package com.example.taskscheduler.auth;

public record ForgotPasswordResponse(
        String message,
        String resetLink,
        long expiresInSeconds) {
}
