package com.school.backend.features.transport.repository;

import com.school.backend.features.transport.entity.StudentTransportAllocation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentTransportRepository
        extends JpaRepository<StudentTransportAllocation, Long> {
    Optional<StudentTransportAllocation> findByStudentId(Long studentId);

    List<StudentTransportAllocation> findByRouteId(Long routeId);
}