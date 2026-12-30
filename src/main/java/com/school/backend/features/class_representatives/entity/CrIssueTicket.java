package com.school.backend.features.class_representatives.entity;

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
@Table(name = "cr_issue_tickets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrIssueTicket extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long crId;

    private Long classId;

    private Long sectionId;

    @Column(nullable = false)
    private String title;

    @Builder.Default
    private String category = "ACADEMIC";

    @Builder.Default
    private String priority = "NORMAL";

    @Column(nullable = false, length = 2000)
    private String description;

    @Builder.Default
    private String status = "OPEN";

    private String resolutionNotes;
}