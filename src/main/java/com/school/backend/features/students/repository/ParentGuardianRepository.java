package com.school.backend.features.students.repository;

import com.school.backend.features.students.entity.ParentGuardian;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParentGuardianRepository extends JpaRepository<ParentGuardian, Long> {
    List<ParentGuardian> findByStudentId(Long studentId);

    List<ParentGuardian> findByUserId(Long userId);

    List<ParentGuardian> findByEmailIgnoreCase(String email);
}