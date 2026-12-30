package com.school.backend.features.examinations.service;

import com.school.backend.features.examinations.entity.ReportCard;
import java.util.List;

public interface ReportCardService {

    ReportCard generate(Long examId, Long studentId, String teacherRemarks);

    List<ReportCard> list(Long examId, Long studentId);
}