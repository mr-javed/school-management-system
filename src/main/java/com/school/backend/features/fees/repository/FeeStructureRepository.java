package com.school.backend.features.fees.repository;

import com.school.backend.features.fees.entity.FeeStructure;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {
    List<FeeStructure> findByClassId(Long classId);
}