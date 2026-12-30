package com.school.backend.features.students.entity;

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
@Table(name = "student_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String admissionNumber;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(unique = true)
    private String email;

    private String phone;

    private LocalDate dateOfBirth;

    private String gender;

    private String bloodGroup;

    private String nationality;

    private String category;

    @Column(length = 500)
    private String address;

    private String city;

    private String state;

    private String postalCode;

    private String photoUrl;

    private Long userId;

    private Long currentClassId;

    private Long currentSectionId;

    private Long academicYearId;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private StudentStatus status = StudentStatus.ACTIVE;

    @Column(length = 1000)
    private String medicalNotes;

    @Column(length = 1000)
    private String coCurricularActivities;
}