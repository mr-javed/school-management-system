package com.school.backend.features.ai_automation.provider.impl;

import com.school.backend.features.ai_automation.provider.AiJsonHelper;
import com.school.backend.features.ai_automation.provider.AiProvider;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OpenAiCompatibleProvider implements AiProvider {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${app.ai.openai-compatible.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${app.ai.openai-compatible.api-key:}")
    private String apiKey;

    @Value("${app.ai.openai-compatible.model:}")
    private String model;

    @Value("${app.ai.request-timeout-ms:30000}")
    private long timeoutMs;

    @Override
    public String providerCode() {
        return "OPENAI_COMPATIBLE";
    }

    @Override
    public boolean isConfigured() {
        return notBlank(baseUrl) && notBlank(apiKey) && notBlank(model);
    }

    @Override
    public AiCompletion generate(String prompt, String fallbackText) {
        if (!isConfigured()) {
            return new AiCompletion(fallbackText, "fallback-template", false);
        }
        try {
            String trimmedBase = baseUrl.trim();
            if (trimmedBase.endsWith("/")) {
                trimmedBase = trimmedBase.substring(0, trimmedBase.length() - 1);
            }
            String endpoint = trimmedBase.endsWith("/chat/completions")
                    ? trimmedBase
                    : trimmedBase + "/chat/completions";

            String body = "{\"model\":\"" + AiJsonHelper.escape(model.trim())
                    + "\",\"messages\":[{\"role\":\"user\",\"content\":\""
                    + AiJsonHelper.escape(prompt) + "\"}]}";

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofMillis(timeoutMs))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                String content = AiJsonHelper.extractStringField(resp.body(), "content");
                return new AiCompletion(
                        content != null && !content.isBlank() ? content : resp.body(), model, true);
            }
            log.warn("OpenAI-compatible provider returned HTTP {}", resp.statusCode());
            return new AiCompletion(
                    fallbackText + "\n\n[AI provider returned HTTP " + resp.statusCode() + "]", model, false);
        } catch (Exception e) {
            log.error("OpenAI-compatible call failed", e);
            return new AiCompletion(
                    fallbackText + "\n\n[AI provider unavailable: " + e.getMessage() + "]", model, false);
        }
    }

    private boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }
}