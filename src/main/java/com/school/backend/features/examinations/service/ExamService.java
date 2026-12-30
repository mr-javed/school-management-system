package com.school.backend.features.examinations.service;

import com.school.backend.features.examinations.dto.ExamDtos.BulkMarksRequest;
import com.school.backend.features.examinations.dto.ExamDtos.ExamRequest;
import com.school.backend.features.examinations.dto.ExamDtos.GradeScaleRequest;
import com.school.backend.features.examinations.dto.ExamDtos.ScheduleRequest;
import com.school.backend.features.examinations.entity.Exam;
import com.school.backend.features.examinations.entity.ExamMark;
import com.school.backend.features.examinations.entity.ExamSchedule;
import com.school.backend.features.examinations.entity.GradeScale;
import java.util.List;

public interface ExamService {

    List<Exam> listExams(Long classId);

    Exam getExam(Long id);

    Exam createExam(ExamRequest request);

    Exam updateExam(Long id, ExamRequest request);

    Exam approveExam(Long id);

    void deleteExam(Long id);

    List<ExamSchedule> schedules(Long examId);

    ExamSchedule addSchedule(Long examId, ScheduleRequest request);

    List<ExamMark> saveBulkMarks(BulkMarksRequest request);

    List<ExamMark> marks(Long examId, Long studentId);

    List<GradeScale> gradeScales();

    GradeScale addGradeScale(GradeScaleRequest request);

    String resolveGrade(double percentage);
}