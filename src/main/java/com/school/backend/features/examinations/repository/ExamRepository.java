package com.school.backend.features.examinations.repository;

import com.school.backend.features.examinations.entity.Exam;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByClassId(Long classId);
}