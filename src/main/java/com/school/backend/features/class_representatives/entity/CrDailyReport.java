package com.school.backend.features.class_representatives.entity;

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
@Table(name = "cr_daily_reports")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrDailyReport extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long crId;

    private Long classId;

    private Long sectionId;

    @Builder.Default
    @Column(nullable = false)
    private LocalDate reportDate = LocalDate.now();

    private Integer presentCount;

    private Integer absentCount;

    @Column(length = 2000)
    private String summary;

    @Column(length = 1000)
    private String pendingTopics;
}