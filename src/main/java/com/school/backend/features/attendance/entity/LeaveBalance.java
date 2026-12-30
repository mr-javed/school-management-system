package com.school.backend.features.attendance.entity;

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
        name = "leave_balances",
        uniqueConstraints = {
            @UniqueConstraint(columnNames = {"applicant_type", "applicant_id", "leave_type", "academic_year_id"})
        })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalance extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "applicant_type", nullable = false, length = 20)
    private String applicantType; // STUDENT or STAFF

    @Column(name = "applicant_id", nullable = false)
    private Long applicantId;

    @Column(name = "leave_type", nullable = false, length = 40)
    private String leaveType; // SICK, CASUAL, EARNED, OTHER

    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;

    @Builder.Default
    @Column(nullable = false)
    private Integer totalAllocated = 12;

    @Builder.Default
    @Column(nullable = false)
    private Integer usedDays = 0;

    public int getRemainingDays() {
        return Math.max(0, totalAllocated - usedDays);
    }
}