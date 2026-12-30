package com.school.backend.features.ai_automation.service;

import com.school.backend.features.ai_automation.provider.AiProvider.AiCompletion;
import com.school.backend.features.ai_automation.provider.AiProviderRegistry;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiProviderService {

    private final AiProviderRegistry providerRegistry;

    public record AiResult(String content, String modelName, boolean liveAiUsed) {}

    public List<String> availableProviders() {
        return providerRegistry.availableProviders();
    }

    public AiResult generate(String prompt, String fallbackText) {
        return providerRegistry.resolveActive()
                .map(provider -> {
                    AiCompletion c = provider.generate(prompt, fallbackText);
                    return new AiResult(c.content(), c.modelName(), c.liveAiUsed());
                })
                .orElseGet(() -> new AiResult(fallbackText, "fallback-template", false));
    }
}