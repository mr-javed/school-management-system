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
@Table(name = "class_representatives")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassRepresentative extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long studentId;

    private String studentName;

    private Long userId;

    @Column(nullable = false)
    private Long classId;

    private Long sectionId;

    private String classLabel;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;
}