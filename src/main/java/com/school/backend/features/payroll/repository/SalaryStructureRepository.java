package com.school.backend.features.payroll.repository;

import com.school.backend.features.payroll.entity.SalaryStructure;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalaryStructureRepository extends JpaRepository<SalaryStructure, Long> {
    Optional<SalaryStructure> findByStaffId(Long staffId);
}