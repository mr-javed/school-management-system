package com.school.backend.features.academics.entity;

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
@Table(name = "subjects")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subject extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Builder.Default
    @Column(nullable = false)
    private String subjectType = "CORE";

    @Builder.Default
    @Column(nullable = false)
    private Integer maxMarks = 100;

    @Builder.Default
    @Column(nullable = false)
    private Integer passMarks = 33;

    private String description;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;
}