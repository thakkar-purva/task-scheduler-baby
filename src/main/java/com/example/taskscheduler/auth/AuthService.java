package com.example.taskscheduler.auth;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final long RESET_TOKEN_TTL_SECONDS = 900;

    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final String passwordResetBaseUrl;
    private final Map<String, DemoUser> usersByEmail;

    public AuthService(
            @Value("${app.password-reset-base-url:http://localhost:8080/reset-password}") String passwordResetBaseUrl) {
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.clock = Clock.systemUTC();
        this.passwordResetBaseUrl = passwordResetBaseUrl;
        this.usersByEmail = Map.of(
                "demo@example.com",
                new DemoUser(
                        "1",
                        "demo@example.com",
                        "Demo User",
                        passwordEncoder.encode("Password123")));
    }

    public LoginResponse login(LoginRequest request) {
        DemoUser user = usersByEmail.get(normalizeEmail(request.email()));
        if (user == null || !passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now(clock).plusSeconds(3600);

        return new LoginResponse(
                accessToken,
                "Bearer",
                expiresAt,
                new UserResponse(user.id(), user.email(), user.name()));
    }

    public ForgotPasswordResponse createPasswordReset(ForgotPasswordRequest request) {
        DemoUser user = usersByEmail.get(normalizeEmail(request.email()));
        String resetLink = null;

        if (user != null) {
            String token = UUID.randomUUID().toString();
            resetLink = passwordResetBaseUrl + "?token=" + token;
        }

        return new ForgotPasswordResponse(
                "If an account exists for that email, a password reset link will be sent.",
                resetLink,
                RESET_TOKEN_TTL_SECONDS);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private record DemoUser(String id, String email, String name, String passwordHash) {
    }
}
