package com.school.backend.features.transport.repository;

import com.school.backend.features.transport.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    boolean existsByVehicleNumberIgnoreCase(String vehicleNumber);
}