package com.school.backend.features.examinations.repository;

import com.school.backend.features.examinations.entity.ExamMark;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamMarkRepository extends JpaRepository<ExamMark, Long> {
    Optional<ExamMark> findByExamIdAndStudentIdAndSubjectId(Long examId, Long studentId, Long subjectId);

    List<ExamMark> findByExamIdAndStudentId(Long examId, Long studentId);

    List<ExamMark> findByExamId(Long examId);

    List<ExamMark> findByStudentId(Long studentId);
}