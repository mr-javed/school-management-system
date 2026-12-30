package com.school.backend.features.facilities.repository;

import com.school.backend.features.facilities.entity.Facility;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacilityRepository extends JpaRepository<Facility, Long> {
    Optional<Facility> findBySlugIgnoreCase(String slug);
}