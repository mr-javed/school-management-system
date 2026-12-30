package com.school.backend.features.staff.repository;

import com.school.backend.features.staff.entity.StaffCategory;
import com.school.backend.features.staff.entity.StaffProfile;
import com.school.backend.features.staff.entity.StaffStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffRepository extends JpaRepository<StaffProfile, Long> {
    Optional<StaffProfile> findByEmployeeCodeIgnoreCase(String employeeCode);

    Optional<StaffProfile> findByEmailIgnoreCase(String email);

    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);

    boolean existsByEmailIgnoreCase(String email);

    Page<StaffProfile> findByFullNameContainingIgnoreCaseOrEmployeeCodeContainingIgnoreCase(
            String fullName, String employeeCode, Pageable pageable);

    Page<StaffProfile> findByCategory(StaffCategory category, Pageable pageable);

    Page<StaffProfile> findByStatus(StaffStatus status, Pageable pageable);

    Page<StaffProfile> findByCategoryAndStatus(
            StaffCategory category, StaffStatus status, Pageable pageable);
}