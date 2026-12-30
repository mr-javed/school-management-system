package com.school.backend.features.certificates.entity;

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
@Table(name = "issued_certificates")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssuedCertificate extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String certificateNumber;

    @Column(nullable = false, unique = true, length = 64)
    private String verificationToken;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private CertificateType type;

    private Long templateId;

    private Long studentId;

    private Long staffId;

    @Column(nullable = false)
    private String recipientName;

    private String recipientReference;

    private String academicSession;

    @Column(length = 4000)
    private String renderedBody;

    private String remarks;

    @Builder.Default
    @Column(nullable = false)
    private LocalDate issueDate = LocalDate.now();

    @Builder.Default
    @Column(nullable = false)
    private boolean revoked = false;
}