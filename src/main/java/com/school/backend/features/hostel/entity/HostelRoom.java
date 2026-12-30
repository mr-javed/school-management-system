package com.school.backend.features.hostel.entity;

import com.school.backend.common.audit.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "hostel_rooms")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HostelRoom extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    private HostelBuilding building;

    @Column(nullable = false, length = 40)
    private String roomNumber;

    private Integer floorNumber;

    @Builder.Default
    @Column(nullable = false)
    private Integer capacity = 2;

    @Builder.Default
    @Column(nullable = false)
    private Integer occupiedBeds = 0;

    private String roomType;

    @Column(precision = 10, scale = 2)
    private BigDecimal monthlyFee;

    @Builder.Default
    @Column(nullable = false)
    private boolean available = true;
}