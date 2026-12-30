package com.school.backend.features.auth.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.auth.dto.AuthDtos.AuthResponse;
import com.school.backend.features.auth.dto.AuthDtos.ChangePasswordRequest;
import com.school.backend.features.auth.dto.AuthDtos.LoginRequest;
import com.school.backend.features.auth.dto.AuthDtos.RegisterRequest;
import com.school.backend.features.auth.dto.AuthDtos.UserView;
import com.school.backend.features.auth.service.AuthService;
import jakarta.validation.Valid;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("Login successful", authService.login(request));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok("Registration successful", authService.register(request));
    }

    @GetMapping("/me")
    public ApiResponse<UserView> me(Principal principal) {
        return ApiResponse.ok(authService.currentUser(principal.getName()));
    }

    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(
            Principal principal, @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(principal.getName(), request);
        return ApiResponse.ok("Password changed successfully", null);
    }
}