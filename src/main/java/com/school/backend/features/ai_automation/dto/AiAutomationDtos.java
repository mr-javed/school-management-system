package com.school.backend.features.ai_automation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class AiAutomationDtos {

    @Data
    public static class AssistantRequest {
        @NotBlank private String question;
        private String context;
    }

    @Data
    public static class QuestionPaperDraftRequest {
        @NotBlank private String className;
        @NotBlank private String subjectName;
        @NotBlank private String topics;
        private Integer totalMarks = 100;
        private String difficulty = "BALANCED";
        private String examType = "HALF_YEARLY";
        private String language = "English";
    }

    @Data
    public static class AcademicReportDraftRequest {
        @NotNull private Long studentId;
        private String term = "Annual Term";
        private String teacherNotes;
        private String language = "English";
    }

    @Data
    public static class PromotionProposalRequest {
        private String title;
        private Long sourceAcademicYearId;
        @NotNull private Long targetAcademicYearId;
        @NotNull private Long sourceClassId;
        @NotNull private Long targetClassId;
        private Long targetSectionId;
        private Double minPassPercentage = 33.0;
        private String remarks;
    }

    @Data
    public static class ProposalReviewRequest {
        private String remarks;
    }
}