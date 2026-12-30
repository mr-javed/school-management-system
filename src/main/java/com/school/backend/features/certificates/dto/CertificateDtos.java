package com.school.backend.features.certificates.dto;

import com.school.backend.features.certificates.entity.CertificateType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

public class CertificateDtos {

    @Data
    public static class TemplateRequest {
        @NotBlank private String name;
        @NotNull private CertificateType type;
        @NotBlank private String bodyTemplate;
        private String logoUrl;
        private String stampUrl;
        private String signatureUrl;
        private String signatoryTitle;
        private Boolean active;
    }

    @Data
    public static class IssueRequest {
        @NotNull private CertificateType type;
        private Long templateId;
        private Long studentId;
        private Long staffId;
        @NotBlank private String recipientName;
        private String recipientReference;
        private String academicSession;
        private String customBody;
        private String remarks;
        private LocalDate issueDate;
    }

    @Data
    @Builder
    public static class VerificationResponse {
        private boolean valid;
        private String certificateNumber;
        private CertificateType type;
        private String recipientName;
        private String academicSession;
        private LocalDate issueDate;
        private boolean revoked;
    }
}