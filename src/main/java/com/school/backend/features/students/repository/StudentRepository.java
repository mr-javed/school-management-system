package com.school.backend.features.students.repository;

import com.school.backend.features.students.entity.StudentProfile;
import com.school.backend.features.students.entity.StudentStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<StudentProfile, Long> {
    Optional<StudentProfile> findByAdmissionNumberIgnoreCase(String admissionNumber);

    boolean existsByAdmissionNumberIgnoreCase(String admissionNumber);

    Page<StudentProfile> findByFullNameContainingIgnoreCaseOrAdmissionNumberContainingIgnoreCase(
            String fullName, String admissionNumber, Pageable pageable);

    Page<StudentProfile> findByCurrentClassId(Long classId, Pageable pageable);

    Page<StudentProfile> findByStatus(StudentStatus status, Pageable pageable);
}