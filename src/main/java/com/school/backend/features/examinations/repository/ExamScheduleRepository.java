package com.school.backend.features.examinations.repository;

import com.school.backend.features.examinations.entity.ExamSchedule;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamScheduleRepository extends JpaRepository<ExamSchedule, Long> {
    List<ExamSchedule> findByExamIdOrderByExamDateAsc(Long examId);
}