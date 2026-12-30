package com.school.backend.common.data;

import java.util.List;

public interface ModuleFeatureService {

    List<ModuleFeatureRecord> listByModule(String moduleKey);

    ModuleFeatureRecord upsert(
            String moduleKey, String featureKey, String title, Boolean enabled, String configJson);
}