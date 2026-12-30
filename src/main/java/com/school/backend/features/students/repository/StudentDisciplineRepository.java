package com.school.backend.features.students.repository;

import com.school.backend.features.students.entity.StudentDisciplineLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentDisciplineRepository extends JpaRepository<StudentDisciplineLog, Long> {
    List<StudentDisciplineLog> findByStudentIdOrderByIncidentDateDesc(Long studentId);

    List<StudentDisciplineLog> findAllByOrderByIncidentDateDesc();
}