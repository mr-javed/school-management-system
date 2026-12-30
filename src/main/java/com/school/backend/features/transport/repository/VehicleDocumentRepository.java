package com.school.backend.features.transport.repository;

import com.school.backend.features.transport.entity.VehicleDocument;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleDocumentRepository extends JpaRepository<VehicleDocument, Long> {
    List<VehicleDocument> findByVehicleIdOrderByExpiryDateAsc(Long vehicleId);
}