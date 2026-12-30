package com.school.backend.features.assignments.repository;

import com.school.backend.features.assignments.entity.Assignment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByClassId(Long classId);

    List<Assignment> findByTeacherId(Long teacherId);
}