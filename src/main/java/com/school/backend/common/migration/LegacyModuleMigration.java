package com.school.backend.common.migration;

import com.school.backend.common.data.ModuleFeatureService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(3)
@RequiredArgsConstructor
public class LegacyModuleMigration implements CommandLineRunner {

    private static final List<String> CORE_MODULES = List.of(
            "academics", "admissions", "ai_automation", "analytics", "assignments",
            "attendance", "auth", "careers", "certificates", "class_representatives",
            "communication", "departments", "events_gallery", "examinations", "facilities",
            "fees", "hostel", "inventory", "library", "media",
            "mentorship", "notices", "notification", "payroll", "school_profile",
            "staff", "students", "timetable", "transport");

    private final ModuleFeatureService moduleFeatureService;

    @Override
    public void run(String... args) {
        for (String moduleKey : CORE_MODULES) {
            moduleFeatureService.upsert(
                    moduleKey,
                    "default",
                    moduleKey.replace('_', ' ') + " module",
                    true,
                    "{\"migrated\":true}");
        }
        log.info("Ensured default module feature flags for {} modules", CORE_MODULES.size());
    }
}