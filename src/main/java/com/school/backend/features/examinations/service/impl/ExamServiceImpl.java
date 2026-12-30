package com.school.backend.features.examinations.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.examinations.dto.ExamDtos.BulkMarksRequest;
import com.school.backend.features.examinations.dto.ExamDtos.ExamRequest;
import com.school.backend.features.examinations.dto.ExamDtos.GradeScaleRequest;
import com.school.backend.features.examinations.dto.ExamDtos.MarkEntryItem;
import com.school.backend.features.examinations.dto.ExamDtos.ScheduleRequest;
import com.school.backend.features.examinations.entity.Exam;
import com.school.backend.features.examinations.entity.ExamMark;
import com.school.backend.features.examinations.entity.ExamSchedule;
import com.school.backend.features.examinations.entity.ExamStatus;
import com.school.backend.features.examinations.entity.GradeScale;
import com.school.backend.features.examinations.repository.ExamMarkRepository;
import com.school.backend.features.examinations.repository.ExamRepository;
import com.school.backend.features.examinations.repository.ExamScheduleRepository;
import com.school.backend.features.examinations.repository.GradeScaleRepository;
import com.school.backend.features.examinations.service.ExamService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final ExamScheduleRepository scheduleRepository;
    private final ExamMarkRepository markRepository;
    private final GradeScaleRepository gradeScaleRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Exam> listExams(Long classId) {
        return classId != null ? examRepository.findByClassId(classId) : examRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Exam getExam(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + id));
    }

    @Override
    @Transactional
    public Exam createExam(ExamRequest request) {
        return examRepository.save(Exam.builder()
                .name(request.getName().trim())
                .examType(request.getExamType())
                .academicYearId(request.getAcademicYearId())
                .classId(request.getClassId())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(request.getStatus() != null ? request.getStatus() : ExamStatus.SCHEDULED)
                .approved(Boolean.TRUE.equals(request.getApproved()))
                .build());
    }

    @Override
    @Transactional
    public Exam updateExam(Long id, ExamRequest request) {
        Exam exam = getExam(id);
        exam.setName(request.getName().trim());
        exam.setExamType(request.getExamType());
        exam.setAcademicYearId(request.getAcademicYearId());
        exam.setClassId(request.getClassId());
        exam.setStartDate(request.getStartDate());
        exam.setEndDate(request.getEndDate());
        if (request.getStatus() != null) {
            exam.setStatus(request.getStatus());
        }
        if (request.getApproved() != null) {
            exam.setApproved(request.getApproved());
        }
        return examRepository.save(exam);
    }

    @Override
    @Transactional
    public Exam approveExam(Long id) {
        Exam exam = getExam(id);
        exam.setApproved(true);
        if (exam.getStatus() == ExamStatus.DRAFT) {
            exam.setStatus(ExamStatus.SCHEDULED);
        }
        return examRepository.save(exam);
    }

    @Override
    @Transactional
    public void deleteExam(Long id) {
        examRepository.delete(getExam(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamSchedule> schedules(Long examId) {
        return scheduleRepository.findByExamIdOrderByExamDateAsc(examId);
    }

    @Override
    @Transactional
    public ExamSchedule addSchedule(Long examId, ScheduleRequest request) {
        Exam exam = getExam(examId);
        return scheduleRepository.save(ExamSchedule.builder()
                .exam(exam)
                .subjectId(request.getSubjectId())
                .subjectName(request.getSubjectName())
                .examDate(request.getExamDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .roomNumber(request.getRoomNumber())
                .maxMarks(request.getMaxMarks() != null ? request.getMaxMarks() : 100.0)
                .passMarks(request.getPassMarks() != null ? request.getPassMarks() : 33.0)
                .build());
    }

    @Override
    @Transactional
    public List<ExamMark> saveBulkMarks(BulkMarksRequest request) {
        getExam(request.getExamId());
        List<ExamMark> saved = new ArrayList<>();
        for (MarkEntryItem item : request.getMarks()) {
            ExamMark mark = markRepository
                    .findByExamIdAndStudentIdAndSubjectId(
                            request.getExamId(), item.getStudentId(), item.getSubjectId())
                    .orElseGet(() -> ExamMark.builder()
                            .examId(request.getExamId())
                            .studentId(item.getStudentId())
                            .subjectId(item.getSubjectId())
                            .build());

            double maxMarks = item.getMaxMarks() != null ? item.getMaxMarks() : 100.0;
            boolean absent = Boolean.TRUE.equals(item.getAbsent());
            double obtained = absent ? 0.0 : item.getMarksObtained();

            if (item.getTheoryMarks() != null) {
                mark.setTheoryMarks(absent ? 0.0 : item.getTheoryMarks());
            }
            if (item.getPracticalMarks() != null) {
                mark.setPracticalMarks(absent ? 0.0 : item.getPracticalMarks());
            }
            if (item.getMaxTheoryMarks() != null) {
                mark.setMaxTheoryMarks(item.getMaxTheoryMarks());
            }
            if (item.getMaxPracticalMarks() != null) {
                mark.setMaxPracticalMarks(item.getMaxPracticalMarks());
            }

            if (item.getTheoryMarks() != null && item.getPracticalMarks() != null && !absent) {
                obtained = item.getTheoryMarks() + item.getPracticalMarks();
            }

            mark.setMarksObtained(obtained);
            mark.setMaxMarks(maxMarks);
            mark.setAbsent(absent);
            mark.setRemarks(item.getRemarks());
            double pct = maxMarks > 0 ? (obtained / maxMarks) * 100.0 : 0.0;
            mark.setGrade(absent ? "AB" : resolveGrade(pct));
            saved.add(markRepository.save(mark));
        }
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamMark> marks(Long examId, Long studentId) {
        if (examId != null && studentId != null) {
            return markRepository.findByExamIdAndStudentId(examId, studentId);
        }
        if (examId != null) {
            return markRepository.findByExamId(examId);
        }
        if (studentId != null) {
            return markRepository.findByStudentId(studentId);
        }
        return markRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GradeScale> gradeScales() {
        return gradeScaleRepository.findAllByOrderByMinPercentageDesc();
    }

    @Override
    @Transactional
    public GradeScale addGradeScale(GradeScaleRequest request) {
        return gradeScaleRepository.save(GradeScale.builder()
                .grade(request.getGrade().trim().toUpperCase())
                .minPercentage(request.getMinPercentage())
                .maxPercentage(request.getMaxPercentage())
                .gradePoints(request.getGradePoints())
                .remark(request.getRemark())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public String resolveGrade(double percentage) {
        List<GradeScale> scales = gradeScaleRepository.findAllByOrderByMinPercentageDesc();
        for (GradeScale scale : scales) {
            if (percentage >= scale.getMinPercentage() && percentage <= scale.getMaxPercentage()) {
                return scale.getGrade();
            }
        }
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B+";
        if (percentage >= 60) return "B";
        if (percentage >= 50) return "C";
        if (percentage >= 33) return "D";
        return "F";
    }
}