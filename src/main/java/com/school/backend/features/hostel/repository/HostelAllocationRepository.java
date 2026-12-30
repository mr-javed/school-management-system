package com.school.backend.features.hostel.repository;

import com.school.backend.features.hostel.entity.HostelAllocation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HostelAllocationRepository extends JpaRepository<HostelAllocation, Long> {
    List<HostelAllocation> findByActiveTrue();

    List<HostelAllocation> findByStudentId(Long studentId);
}