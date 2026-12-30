package com.school.backend.features.communication.entity;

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
@Table(name = "direct_messages")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DirectMessage extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String threadKey;

    private Long studentId;

    @Column(nullable = false)
    private Long senderUserId;

    private String senderName;

    private String senderRole;

    @Column(nullable = false)
    private Long recipientUserId;

    private String recipientName;

    private String recipientRole;

    @Column(length = 200)
    private String subject;

    @Column(nullable = false, length = 3000)
    private String body;

    private String attachmentUrl;

    @Builder.Default
    @Column(nullable = false)
    private boolean readFlag = false;

    private Instant readAt;
}