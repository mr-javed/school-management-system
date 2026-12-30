package com.school.backend.features.auth.service;

import com.school.backend.features.auth.entity.Permission;
import com.school.backend.features.auth.entity.RolePermission;
import com.school.backend.features.auth.entity.UserRole;
import java.util.List;

public interface PermissionService {

    List<Permission> allPermissions();

    List<RolePermission> permissionsForRole(UserRole role);

    RolePermission grant(UserRole role, String permissionCode, boolean granted);

    boolean hasPermission(UserRole role, String permissionCode);
}