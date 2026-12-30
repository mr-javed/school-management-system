package com.school.backend.features.admissions.repository;

import com.school.backend.features.admissions.entity.AdmissionApplication;
import com.school.backend.features.admissions.entity.AdmissionStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdmissionApplicationRepository extends JpaRepository<AdmissionApplication, Long> {
    Optional<AdmissionApplication> findByApplicationNumberIgnoreCase(String applicationNumber);

    Page<AdmissionApplication> findByStatus(AdmissionStatus status, Pageable pageable);
}