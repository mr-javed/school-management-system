package com.school.backend.features.transport.repository;

import com.school.backend.features.transport.entity.VehicleGpsLocation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleGpsLocationRepository extends JpaRepository<VehicleGpsLocation, Long> {
    Optional<VehicleGpsLocation> findTopByVehicleIdOrderByRecordedAtDesc(Long vehicleId);
}