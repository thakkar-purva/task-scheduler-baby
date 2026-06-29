package com.example.taskscheduler.auth;

public record UserResponse(
        String id,
        String email,
        String name) {
}
