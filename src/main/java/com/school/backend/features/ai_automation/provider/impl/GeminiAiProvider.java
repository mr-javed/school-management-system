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
public class GeminiAiProvider implements AiProvider {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${app.ai.gemini.api-key:}")
    private String apiKey;

    @Value("${app.ai.gemini.model:gemini-2.5-flash}")
    private String model;

    @Value("${app.ai.request-timeout-ms:30000}")
    private long timeoutMs;

    @Override
    public String providerCode() {
        return "GEMINI";
    }

    @Override
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank() && model != null && !model.isBlank();
    }

    @Override
    public AiCompletion generate(String prompt, String fallbackText) {
        if (!isConfigured()) {
            return new AiCompletion(fallbackText, "fallback-template", false);
        }
        try {
            String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                    + model.trim() + ":generateContent";
            String body = "{\"contents\":[{\"parts\":[{\"text\":\""
                    + AiJsonHelper.escape(prompt) + "\"}]}]}";

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofMillis(timeoutMs))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                String text = AiJsonHelper.extractStringField(resp.body(), "text");
                return new AiCompletion(
                        text != null && !text.isBlank() ? text : resp.body(), model, true);
            }
            log.warn("Gemini returned HTTP {}", resp.statusCode());
            return new AiCompletion(
                    fallbackText + "\n\n[Gemini returned HTTP " + resp.statusCode() + "]", model, false);
        } catch (Exception e) {
            log.error("Gemini call failed", e);
            return new AiCompletion(
                    fallbackText + "\n\n[Gemini unavailable: " + e.getMessage() + "]", model, false);
        }
    }
}