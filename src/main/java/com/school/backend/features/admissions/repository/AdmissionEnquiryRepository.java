package com.school.backend.features.admissions.repository;

import com.school.backend.features.admissions.entity.AdmissionEnquiry;
import com.school.backend.features.admissions.entity.EnquiryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdmissionEnquiryRepository extends JpaRepository<AdmissionEnquiry, Long> {
    Page<AdmissionEnquiry> findByStatus(EnquiryStatus status, Pageable pageable);
}