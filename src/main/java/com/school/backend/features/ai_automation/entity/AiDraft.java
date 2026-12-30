package com.school.backend.features.ai_automation.entity;

import com.school.backend.common.audit.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ai_drafts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiDraft extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String draftType; // ASSISTANT, PERFORMANCE_ANALYSIS, QUESTION_PAPER, ACADEMIC_REPORT

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 4000)
    private String promptContext;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String generatedContent;

    private Long studentId;

    private String className;

    private String subjectName;

    private String requestedBy;

    private String providerModel;

    @Builder.Default
    @Column(nullable = false)
    private boolean liveAiUsed = false;
}