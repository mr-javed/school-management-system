package com.school.backend.features.examinations.entity;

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
@Table(name = "grade_scales")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeScale extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String grade;

    @Column(nullable = false)
    private Double minPercentage;

    @Column(nullable = false)
    private Double maxPercentage;

    private Double gradePoints;

    private String remark;
}