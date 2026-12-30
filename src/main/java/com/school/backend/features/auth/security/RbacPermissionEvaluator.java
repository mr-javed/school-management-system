package com.school.backend.features.auth.security;

import com.school.backend.features.auth.entity.UserPrincipal;
import com.school.backend.features.auth.entity.UserRole;
import com.school.backend.features.auth.service.PermissionService;
import java.io.Serializable;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RbacPermissionEvaluator implements PermissionEvaluator {

    private final PermissionService permissionService;

    @Override
    public boolean hasPermission(
            Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || !authentication.isAuthenticated() || permission == null) {
            return false;
        }
        UserRole role = extractRole(authentication);
        if (role == null) {
            return false;
        }
        return permissionService.hasPermission(role, permission.toString());
    }

    @Override
    public boolean hasPermission(
            Authentication authentication,
            Serializable targetId,
            String targetType,
            Object permission) {
        return hasPermission(authentication, targetType, permission);
    }

    private UserRole extractRole(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserPrincipal up) {
            return up.getRole();
        }
        return authentication.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(auth -> auth.startsWith("ROLE_"))
                .map(auth -> auth.substring(5))
                .map(name -> {
                    try {
                        return UserRole.valueOf(name);
                    } catch (IllegalArgumentException e) {
                        return null;
                    }
                })
                .filter(r -> r != null)
                .findFirst()
                .orElse(null);
    }
}