package com.school.backend.common.data;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModuleFeatureRepository extends JpaRepository<ModuleFeatureRecord, Long> {
    List<ModuleFeatureRecord> findByModuleKeyIgnoreCase(String moduleKey);

    Optional<ModuleFeatureRecord> findByModuleKeyIgnoreCaseAndFeatureKeyIgnoreCase(
            String moduleKey, String featureKey);
}