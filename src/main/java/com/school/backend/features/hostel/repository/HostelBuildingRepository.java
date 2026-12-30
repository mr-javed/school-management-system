package com.school.backend.features.hostel.repository;

import com.school.backend.features.hostel.entity.HostelBuilding;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HostelBuildingRepository extends JpaRepository<HostelBuilding, Long> {
    boolean existsByCodeIgnoreCase(String code);
}