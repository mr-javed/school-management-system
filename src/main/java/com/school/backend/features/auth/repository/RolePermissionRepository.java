package com.school.backend.features.auth.repository;

import com.school.backend.features.auth.entity.RolePermission;
import com.school.backend.features.auth.entity.UserRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {
    List<RolePermission> findByRole(UserRole role);

    Optional<RolePermission> findByRoleAndPermissionCode(UserRole role, String permissionCode);
}