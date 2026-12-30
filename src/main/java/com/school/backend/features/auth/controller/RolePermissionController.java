package com.school.backend.features.auth.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.auth.entity.Permission;
import com.school.backend.features.auth.entity.RolePermission;
import com.school.backend.features.auth.entity.UserRole;
import com.school.backend.features.auth.entity.UserPrincipal;
import com.school.backend.features.auth.service.PermissionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/roles-permissions")
@RequiredArgsConstructor
public class RolePermissionController {

    private final PermissionService permissionService;

    public record PermissionGrant(
            @NotNull UserRole role,
            @NotBlank String permissionCode,
            boolean granted) {}

    public record GrantRequest(@NotNull UserRole role, boolean granted) {}

    @GetMapping("/permissions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<List<Permission>> allPermissions() {
        return ApiResponse.ok(permissionService.allPermissions());
    }

    @GetMapping("/{role}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<List<RolePermission>> byRole(@PathVariable UserRole role) {
        return ApiResponse.ok(permissionService.permissionsForRole(role));
    }

    @GetMapping("/me")
    public ApiResponse<List<RolePermission>> myPermissions(Authentication authentication) {
        if (authentication.getPrincipal() instanceof UserPrincipal principal) {
            return ApiResponse.ok(permissionService.permissionsForRole(principal.getRole()));
        }
        return ApiResponse.ok(List.of());
    }

    @PostMapping("/grant")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<RolePermission> grant(@Valid @RequestBody PermissionGrant grant) {
        return ApiResponse.ok(
                "Permission updated",
                permissionService.grant(grant.role(), grant.permissionCode(), grant.granted()));
    }
}