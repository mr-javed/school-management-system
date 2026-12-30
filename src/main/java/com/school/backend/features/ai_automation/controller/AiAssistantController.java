package com.school.backend.features.ai_automation.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.AcademicReportDraftRequest;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.AssistantRequest;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.QuestionPaperDraftRequest;
import com.school.backend.features.ai_automation.entity.AiDraft;
import com.school.backend.features.ai_automation.service.AiAutomationService;
import com.school.backend.features.ai_automation.service.AiProviderService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER','STAFF')")
public class AiAssistantController {

    private final AiAutomationService aiService;
    private final AiProviderService aiProviderService;

    @GetMapping("/providers")
    public ApiResponse<List<String>> providers() {
        return ApiResponse.ok(aiProviderService.availableProviders());
    }

    @PostMapping("/assistant")
    public ApiResponse<AiDraft> askAssistant(
            Authentication auth,
            @Valid @RequestBody AssistantRequest request) {
        return ApiResponse.ok("Response generated", aiService.askAssistant(request, auth.getName()));
    }

    @PostMapping("/performance-analysis/{studentId}")
    public ApiResponse<AiDraft> analyzePerformance(
            Authentication auth,
            @PathVariable Long studentId) {
        return ApiResponse.ok("Performance analysis ready",
                aiService.analyzeStudentPerformance(studentId, auth.getName()));
    }

    @PostMapping("/drafts/question-paper")
    public ApiResponse<AiDraft> draftQuestionPaper(
            Authentication auth,
            @Valid @RequestBody QuestionPaperDraftRequest request) {
        return ApiResponse.ok("Question paper draft created",
                aiService.generateQuestionPaperDraft(request, auth.getName()));
    }

    @PostMapping("/drafts/academic-report")
    public ApiResponse<AiDraft> draftAcademicReport(
            Authentication auth,
            @Valid @RequestBody AcademicReportDraftRequest request) {
        return ApiResponse.ok("Academic report draft created",
                aiService.generateAcademicReportDraft(request, auth.getName()));
    }

    @GetMapping("/drafts")
    public ApiResponse<List<AiDraft>> listDrafts(
            @RequestParam(required = false) String draftType,
            @RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(aiService.listDrafts(draftType, studentId));
    }

    @GetMapping("/drafts/{id}")
    public ApiResponse<AiDraft> getDraft(@PathVariable Long id) {
        return ApiResponse.ok(aiService.getDraft(id));
    }
}