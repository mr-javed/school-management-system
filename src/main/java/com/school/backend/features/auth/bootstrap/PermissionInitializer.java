package com.school.backend.features.auth.bootstrap;

import com.school.backend.features.auth.entity.Permission;
import com.school.backend.features.auth.entity.UserRole;
import com.school.backend.features.auth.repository.PermissionRepository;
import com.school.backend.features.auth.service.PermissionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class PermissionInitializer implements CommandLineRunner {

    private static final List<String> MODULES = List.of(
            "academics", "admissions", "ai_automation", "analytics", "assignments",
            "attendance", "auth", "careers", "certificates", "class_representatives",
            "communication", "departments", "events_gallery", "examinations", "facilities",
            "fees", "hostel", "inventory", "library", "media",
            "mentorship", "notices", "notification", "payroll", "school_profile",
            "staff", "students", "timetable", "transport");

    private final PermissionRepository permissionRepository;
    private final PermissionService permissionService;

    @Override
    @Transactional
    public void run(String... args) {
        for (String mod : MODULES) {
            for (String action : List.of("READ", "WRITE", "DELETE", "APPROVE")) {
                String code = mod.toUpperCase() + "_" + action;
                if (!permissionRepository.existsByCode(code)) {
                    permissionRepository.save(Permission.builder()
                            .code(code)
                            .moduleKey(mod)
                            .description(action + " access for " + mod)
                            .build());
                }
                permissionService.grant(UserRole.SUPER_ADMIN, code, true);
                permissionService.grant(UserRole.ADMIN, code, true);
            }
        }
        log.info("Initialized default RBAC permissions across {} modules", MODULES.size());
    }
}