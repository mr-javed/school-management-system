package com.school.backend.features.auth.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.dto.PageResponse;
import com.school.backend.features.auth.dto.AuthDtos.CreateUserRequest;
import com.school.backend.features.auth.dto.AuthDtos.UpdateUserRequest;
import com.school.backend.features.auth.dto.AuthDtos.UserView;
import com.school.backend.features.auth.entity.UserRole;
import com.school.backend.features.auth.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/users")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
public class UserManagementController {

    private final AuthService authService;

    public record ResetPasswordRequest(
            @NotBlank @Size(min = 6, max = 128) String newPassword) {}

    @GetMapping
    public ApiResponse<PageResponse<UserView>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UserRole role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(authService.listUsers(
                search, role, PageRequest.of(page, size, Sort.by("id").descending())));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserView> create(@Valid @RequestBody CreateUserRequest request) {
        return ApiResponse.ok("User created", authService.createUser(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<UserView> update(
            @PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return ApiResponse.ok("User updated", authService.updateUser(id, request));
    }

    @PostMapping("/{id}/reset-password")
    public ApiResponse<Void> resetPassword(
            @PathVariable Long id, @Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(id, request.newPassword());
        return ApiResponse.ok("Password reset successfully", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        authService.deleteUser(id);
        return ApiResponse.ok("User deleted", null);
    }
}