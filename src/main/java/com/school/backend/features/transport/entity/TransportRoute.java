package com.school.backend.features.transport.entity;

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
@Table(name = "transport_routes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransportRoute extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    private Long vehicleId;

    private String startPoint;

    private String endPoint;

    @Column(precision = 10, scale = 2)
    private BigDecimal monthlyFee;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;
}