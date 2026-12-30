package com.school.backend.features.ai_automation.service;

import com.school.backend.features.ai_automation.dto.AiAutomationDtos.AcademicReportDraftRequest;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.AssistantRequest;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.PromotionProposalRequest;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.QuestionPaperDraftRequest;
import com.school.backend.features.ai_automation.entity.AiDraft;
import com.school.backend.features.ai_automation.entity.PromotionProposal;
import java.util.List;
import java.util.Map;

public interface AiAutomationService {

    AiDraft askAssistant(AssistantRequest req, String userEmail);

    AiDraft analyzeStudentPerformance(Long studentId, String userEmail);

    AiDraft generateQuestionPaperDraft(QuestionPaperDraftRequest req, String userEmail);

    AiDraft generateAcademicReportDraft(AcademicReportDraftRequest req, String userEmail);

    List<AiDraft> listDrafts(String draftType, Long studentId);

    AiDraft getDraft(Long id);

    Map<String, Object> getInsightsSummary();

    PromotionProposal proposePromotion(PromotionProposalRequest req, String userEmail);

    List<PromotionProposal> listProposals(String status);

    PromotionProposal approveProposal(Long proposalId, String approverEmail, String remarks);

    PromotionProposal rejectProposal(Long proposalId, String reviewerEmail, String remarks);
}