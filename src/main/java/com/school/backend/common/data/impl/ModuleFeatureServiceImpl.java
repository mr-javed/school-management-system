package com.school.backend.common.data.impl;

import com.school.backend.common.data.ModuleFeatureRecord;
import com.school.backend.common.data.ModuleFeatureRepository;
import com.school.backend.common.data.ModuleFeatureService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ModuleFeatureServiceImpl implements ModuleFeatureService {

    private final ModuleFeatureRepository moduleFeatureRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ModuleFeatureRecord> listByModule(String moduleKey) {
        return (moduleKey != null && !moduleKey.isBlank())
                ? moduleFeatureRepository.findByModuleKeyIgnoreCase(moduleKey.trim())
                : moduleFeatureRepository.findAll();
    }

    @Override
    @Transactional
    public ModuleFeatureRecord upsert(
            String moduleKey, String featureKey, String title, Boolean enabled, String configJson) {
        ModuleFeatureRecord record = moduleFeatureRepository
                .findByModuleKeyIgnoreCaseAndFeatureKeyIgnoreCase(moduleKey.trim(), featureKey.trim())
                .orElseGet(() -> ModuleFeatureRecord.builder()
                        .moduleKey(moduleKey.trim().toLowerCase())
                        .featureKey(featureKey.trim().toLowerCase())
                        .title(title != null ? title : featureKey.trim())
                        .enabled(true)
                        .build());

        if (title != null && !title.isBlank()) {
            record.setTitle(title);
        }
        if (enabled != null) {
            record.setEnabled(enabled);
        }
        if (configJson != null) {
            record.setConfigJson(configJson);
        }
        return moduleFeatureRepository.save(record);
    }
}