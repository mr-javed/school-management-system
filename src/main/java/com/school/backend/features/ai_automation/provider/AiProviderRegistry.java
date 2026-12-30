package com.school.backend.features.ai_automation.provider;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AiProviderRegistry {

    private final Map<String, AiProvider> providers;

    @Value("${app.ai.enabled:false}")
    private boolean aiEnabled;

    @Value("${app.ai.default-provider:gemini}")
    private String defaultProvider;

    public AiProviderRegistry(List<AiProvider> discovered) {
        Map<String, AiProvider> map = new LinkedHashMap<>();
        for (AiProvider p : discovered) {
            String key = normalize(p.providerCode());
            if (map.containsKey(key)) {
                throw new IllegalStateException("Duplicate AiProvider code: " + key);
            }
            map.put(key, p);
        }
        this.providers = Map.copyOf(map);
    }

    public Optional<AiProvider> resolveActive() {
        if (!aiEnabled) {
            return Optional.empty();
        }
        String preferred = normalize(defaultProvider);
        if ("OPENAI".equals(preferred)) {
            preferred = "OPENAI_COMPATIBLE";
        }
        AiProvider chosen = providers.get(preferred);
        if (chosen != null && chosen.isConfigured()) {
            return Optional.of(chosen);
        }
        return providers.values().stream()
                .filter(AiProvider::isConfigured)
                .findFirst();
    }

    public List<String> availableProviders() {
        return providers.keySet().stream().sorted().toList();
    }

    private String normalize(String code) {
        return code != null ? code.trim().toUpperCase(Locale.ROOT) : "";
    }
}