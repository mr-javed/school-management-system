package com.school.backend.features.ai_automation.backup;

import com.school.backend.common.exception.BusinessRuleException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BackupStorageRegistry {

    private final Map<String, BackupStorageTarget> targets;

    @Value("${app.backup.storage-provider:local}")
    private String activeTarget;

    public BackupStorageRegistry(List<BackupStorageTarget> discovered) {
        Map<String, BackupStorageTarget> map = new LinkedHashMap<>();
        for (BackupStorageTarget target : discovered) {
            String key = normalize(target.targetCode());
            if (map.containsKey(key)) {
                throw new IllegalStateException("Duplicate BackupStorageTarget code: " + key);
            }
            map.put(key, target);
        }
        this.targets = Map.copyOf(map);
    }

    public BackupStorageTarget getActive() {
        return get(activeTarget);
    }

    public BackupStorageTarget get(String targetCode) {
        if (targetCode == null || targetCode.isBlank()) {
            throw new BusinessRuleException("Backup storage target is required");
        }
        BackupStorageTarget target = targets.get(normalize(targetCode));
        if (target == null) {
            throw new BusinessRuleException("Unsupported backup target: " + targetCode);
        }
        return target;
    }

    private String normalize(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}