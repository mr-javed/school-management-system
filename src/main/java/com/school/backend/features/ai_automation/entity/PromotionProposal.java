package com.school.backend.features.ai_automation.entity;

import com.school.backend.common.audit.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "promotion_proposals")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionProposal extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    private Long sourceAcademicYearId;

    @Column(nullable = false)
    private Long targetAcademicYearId;

    @Column(nullable = false)
    private Long sourceClassId;

    @Column(nullable = false)
    private Long targetClassId;

    private Long targetSectionId;

    private Double minPassPercentage;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String studentIdsCsv;

    @Column(nullable = false)
    private Integer studentCount;

    @Builder.Default
    @Column(nullable = false, length = 30)
    private String status = "PENDING_APPROVAL"; // PENDING_APPROVAL, APPROVED, REJECTED

    private String proposedBy;

    private String reviewedBy;

    private Instant reviewedAt;

    @Column(length = 1000)
    private String remarks;
}