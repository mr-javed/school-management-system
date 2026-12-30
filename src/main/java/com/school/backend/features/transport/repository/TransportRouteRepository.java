package com.school.backend.features.transport.repository;

import com.school.backend.features.transport.entity.TransportRoute;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransportRouteRepository extends JpaRepository<TransportRoute, Long> {
    boolean existsByCodeIgnoreCase(String code);
}