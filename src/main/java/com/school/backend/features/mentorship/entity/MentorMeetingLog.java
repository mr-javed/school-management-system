package com.school.backend.features.mentorship.entity;

import com.school.backend.common.audit.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "mentor_meeting_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MentorMeetingLog extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long mentorGroupId;

    private Long mentorId;

    @Builder.Default
    @Column(nullable = false)
    private LocalDate meetingDate = LocalDate.now();

    @Column(nullable = false)
    private String topic;

    @Column(length = 2000)
    private String notes;

    @Column(length = 1000)
    private String actionItems;

    @Builder.Default
    @Column(nullable = false)
    private boolean parentContacted = false;
}