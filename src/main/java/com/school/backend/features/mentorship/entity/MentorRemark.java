package com.school.backend.features.mentorship.entity;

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
@Table(name = "mentor_remarks")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MentorRemark extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long studentId;

    @Column(nullable = false)
    private Long mentorId;

    @Builder.Default
    private String category = "ACADEMIC";

    @Column(nullable = false, length = 2000)
    private String remark;

    @Builder.Default
    private boolean sharedWithParent = true;
}