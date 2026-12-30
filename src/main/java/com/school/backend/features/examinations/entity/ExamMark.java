package com.school.backend.features.examinations.entity;

import com.school.backend.common.audit.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "exam_marks",
        uniqueConstraints = {
            @UniqueConstraint(columnNames = {"exam_id", "student_id", "subject_id"})
        })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamMark extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Builder.Default
    @Column(nullable = false)
    private Double theoryMarks = 0.0;

    @Builder.Default
    @Column(nullable = false)
    private Double practicalMarks = 0.0;

    @Builder.Default
    @Column(nullable = false)
    private Double maxTheoryMarks = 80.0;

    @Builder.Default
    @Column(nullable = false)
    private Double maxPracticalMarks = 20.0;

    @Column(nullable = false)
    private Double marksObtained;

    @Builder.Default
    @Column(nullable = false)
    private Double maxMarks = 100.0;

    private String grade;

    private String remarks;

    @Builder.Default
    @Column(nullable = false)
    private boolean absent = false;
}