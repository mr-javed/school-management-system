package com.school.backend.features.timetable.repository;

import com.school.backend.features.timetable.entity.SubstituteAllocation;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubstituteAllocationRepository extends JpaRepository<SubstituteAllocation, Long> {
    List<SubstituteAllocation> findByAllocationDate(LocalDate allocationDate);
}