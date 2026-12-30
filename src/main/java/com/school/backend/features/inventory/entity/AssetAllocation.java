package com.school.backend.features.inventory.entity;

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
@Table(name = "inventory_allocations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetAllocation extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long assetId;

    private String assetName;

    @Column(nullable = false)
    private String assigneeType;

    @Column(nullable = false)
    private Long assigneeId;

    private String assigneeName;

    @Builder.Default
    @Column(nullable = false)
    private Integer quantity = 1;

    @Builder.Default
    @Column(nullable = false)
    private LocalDate allocatedDate = LocalDate.now();

    private LocalDate returnedDate;

    @Builder.Default
    @Column(nullable = false)
    private boolean returned = false;
}