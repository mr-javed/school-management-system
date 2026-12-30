package com.school.backend.features.students.entity;

import com.school.backend.common.audit.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "parent_guardians")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParentGuardian extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String relation;

    @Column(nullable = false)
    private String phone;

    private String email;

    private String occupation;

    @Column(length = 500)
    private String address;

    @Builder.Default
    @Column(nullable = false)
    private boolean primaryContact = false;
}