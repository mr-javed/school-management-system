package com.school.backend.features.examinations.repository;

import com.school.backend.features.examinations.entity.ReportCard;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportCardRepository extends JpaRepository<ReportCard, Long> {
    Optional<ReportCard> findByExamIdAndStudentId(Long examId, Long studentId);

    List<ReportCard> findByExamId(Long examId);

    List<ReportCard> findByStudentId(Long studentId);
}