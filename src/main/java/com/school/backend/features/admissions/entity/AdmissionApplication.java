package com.school.backend.features.admissions.entity;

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
@Table(name = "admission_applications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionApplication extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String applicationNumber;

    @Column(nullable = false)
    private String studentName;

    private LocalDate dateOfBirth;

    private String gender;

    private String previousSchool;

    private Long targetClassId;

    private String targetClassName;

    private Long academicYearId;

    @Column(nullable = false)
    private String parentName;

    @Column(nullable = false)
    private String phone;

    private String email;

    @Column(length = 500)
    private String address;

    @Column(length = 1500)
    private String remarks;

    @Column(length = 1500)
    private String reviewNotes;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AdmissionStatus status = AdmissionStatus.SUBMITTED;
}