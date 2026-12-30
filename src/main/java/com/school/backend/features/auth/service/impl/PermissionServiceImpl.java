package com.school.backend.features.auth.service.impl;

import com.school.backend.features.auth.entity.Permission;
import com.school.backend.features.auth.entity.RolePermission;
import com.school.backend.features.auth.entity.UserRole;
import com.school.backend.features.auth.repository.PermissionRepository;
import com.school.backend.features.auth.repository.RolePermissionRepository;
import com.school.backend.features.auth.service.PermissionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Permission> allPermissions() {
        return permissionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RolePermission> permissionsForRole(UserRole role) {
        return rolePermissionRepository.findByRole(role);
    }

    @Override
    @Transactional
    public RolePermission grant(UserRole role, String permissionCode, boolean granted) {
        RolePermission rp = rolePermissionRepository
                .findByRoleAndPermissionCode(role, permissionCode)
                .orElseGet(() -> RolePermission.builder()
                        .role(role)
                        .permissionCode(permissionCode)
                        .granted(granted)
                        .build());
        rp.setGranted(granted);
        return rolePermissionRepository.save(rp);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasPermission(UserRole role, String permissionCode) {
        if (role == UserRole.SUPER_ADMIN) {
            return true;
        }
        return rolePermissionRepository
                .findByRoleAndPermissionCode(role, permissionCode)
                .map(RolePermission::isGranted)
                .orElse(false);
    }
}