package com.school.backend.features.careers.entity;

import com.school.backend.common.audit.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "job_openings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobOpening extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String department;

    private String location;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EmploymentType employmentType = EmploymentType.FULL_TIME;

    private String experienceRequired;

    private String salaryRange;

    @Column(length = 4000)
    private String description;

    @Column(length = 2000)
    private String requirements;

    private LocalDate closingDate;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private JobOpeningStatus status = JobOpeningStatus.OPEN;
}