package com.school.backend.features.students.repository;

import com.school.backend.features.students.entity.StudentEnrollment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentEnrollmentRepository extends JpaRepository<StudentEnrollment, Long> {
    List<StudentEnrollment> findByStudentIdOrderByIdDesc(Long studentId);

    List<StudentEnrollment> findByStudentIdOrderByEnrolledDateDesc(Long studentId);
}