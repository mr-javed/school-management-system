package com.school.backend.features.class_representatives.repository;

import com.school.backend.features.class_representatives.entity.CrDailyReport;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CrDailyReportRepository extends JpaRepository<CrDailyReport, Long> {
    List<CrDailyReport> findByClassIdOrderByReportDateDesc(Long classId);
}