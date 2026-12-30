package com.school.backend.features.examinations.repository;

import com.school.backend.features.examinations.entity.GradeScale;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GradeScaleRepository extends JpaRepository<GradeScale, Long> {
    List<GradeScale> findAllByOrderByMinPercentageDesc();
}