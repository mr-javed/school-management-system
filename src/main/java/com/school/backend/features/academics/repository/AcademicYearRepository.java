package com.school.backend.features.academics.repository;

import com.school.backend.features.academics.entity.AcademicYear;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {
    Optional<AcademicYear> findByCurrentYearTrue();

    List<AcademicYear> findAllByOrderByStartDateDesc();

    boolean existsByNameIgnoreCase(String name);
}