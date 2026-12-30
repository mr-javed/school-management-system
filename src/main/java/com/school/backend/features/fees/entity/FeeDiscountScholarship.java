package com.school.backend.features.fees.entity;

import com.school.backend.common.audit.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "fee_discounts_scholarships")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeDiscountScholarship extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String discountType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal value;

    private String description;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;
}