package com.school.backend.features.ai_automation.provider;

public interface AiProvider {

    String providerCode(); // GEMINI, OPENAI_COMPATIBLE, CLAUDE, OLLAMA

    boolean isConfigured();

    AiCompletion generate(String prompt, String fallbackText);

    record AiCompletion(String content, String modelName, boolean liveAiUsed) {}
}