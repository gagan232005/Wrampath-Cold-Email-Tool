package com.wrampath.controller;

import com.wrampath.dto.AuthResponse;
import com.wrampath.dto.LoginRequest;
import com.wrampath.dto.RegisterRequest;
import com.wrampath.dto.ForgotPasswordRequest;
import com.wrampath.dto.ResetPasswordRequest;
import com.wrampath.entity.User;
import com.wrampath.security.CurrentUserService;
import com.wrampath.service.AuthService;
import com.wrampath.service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User registration, login, and password recovery")
public class AuthController {
    private final AuthService authService;
    private final CurrentUserService currentUserService;
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, CurrentUserService currentUserService,
                          PasswordResetService passwordResetService) {
        this.authService = authService;
        this.currentUserService = currentUserService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user account")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and return JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Send a password reset link")
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestReset(request.email());
        return ResponseEntity.ok(Map.of("message", "If an account exists for that email, a reset link has been sent."));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using a valid reset token")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request);
        return ResponseEntity.ok(Map.of("message", "Password reset successfully. You can now sign in."));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user summary")
    public ResponseEntity<Map<String, Object>> me() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(Map.of("userId", user.getId(), "fullName", user.getFullName(),
                "email", user.getEmail(), "role", user.getRole(), "emailVerified", user.isEmailVerified()));
    }
}
