package com.school.backend.features.transport.repository;

import com.school.backend.features.transport.entity.VehicleMaintenance;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleMaintenanceRepository extends JpaRepository<VehicleMaintenance, Long> {
    List<VehicleMaintenance> findByVehicleIdOrderByServiceDateDesc(Long vehicleId);
}