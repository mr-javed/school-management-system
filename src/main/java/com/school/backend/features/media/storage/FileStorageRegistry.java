package com.school.backend.features.media.storage;

import com.school.backend.common.exception.BusinessRuleException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FileStorageRegistry {

    private final Map<String, FileStorageService> providers;

    @Value("${app.media.storage-provider:LOCAL}")
    private String activeProvider;

    public FileStorageRegistry(List<FileStorageService> discovered) {
        Map<String, FileStorageService> map = new LinkedHashMap<>();
        for (FileStorageService provider : discovered) {
            String key = normalize(provider.providerCode());
            if (map.containsKey(key)) {
                throw new IllegalStateException("Duplicate FileStorageService provider: " + key);
            }
            map.put(key, provider);
        }
        this.providers = Map.copyOf(map);
    }

    public FileStorageService getActive() {
        return get(activeProvider);
    }

    public FileStorageService get(String providerCode) {
        if (providerCode == null || providerCode.isBlank()) {
            throw new BusinessRuleException("Storage provider code is required");
        }
        FileStorageService svc = providers.get(normalize(providerCode));
        if (svc == null) {
            throw new BusinessRuleException("Unsupported storage provider: " + providerCode);
        }
        return svc;
    }

    public List<String> availableProviders() {
        return providers.keySet().stream().sorted().toList();
    }

    private String normalize(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}