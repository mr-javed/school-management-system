package com.school.backend.features.notification.entity;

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
@Table(name = "messaging_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessagingLog extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String channel; // IN_APP, EMAIL, SMS, WHATSAPP

    @Column(nullable = false, length = 160)
    private String recipient;

    @Column(length = 200)
    private String subject;

    @Column(length = 1000)
    private String messagePreview;

    @Column(nullable = false, length = 40)
    private String status; // SENT, SKIPPED_NOT_CONFIGURED, FAILED

    @Column(length = 1000)
    private String details;

    @Builder.Default
    @Column(nullable = false)
    private Instant attemptedAt = Instant.now();
}