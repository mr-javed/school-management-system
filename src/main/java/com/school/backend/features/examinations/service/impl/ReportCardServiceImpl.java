package com.school.backend.features.examinations.service.impl;

import com.school.backend.features.examinations.entity.ExamMark;
import com.school.backend.features.examinations.entity.ReportCard;
import com.school.backend.features.examinations.repository.ExamMarkRepository;
import com.school.backend.features.examinations.repository.ReportCardRepository;
import com.school.backend.features.examinations.service.ExamService;
import com.school.backend.features.examinations.service.ReportCardService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportCardServiceImpl implements ReportCardService {

    private final ExamMarkRepository markRepository;
    private final ReportCardRepository reportCardRepository;
    private final ExamService examService;

    @Override
    @Transactional
    public ReportCard generate(Long examId, Long studentId, String teacherRemarks) {
        List<ExamMark> marks = markRepository.findByExamIdAndStudentId(examId, studentId);
        double obtained = marks.stream().mapToDouble(ExamMark::getMarksObtained).sum();
        double max = marks.stream().mapToDouble(ExamMark::getMaxMarks).sum();
        double pct = max > 0 ? (obtained / max) * 100.0 : 0.0;
        String grade = examService.resolveGrade(pct);
        boolean passed = pct >= 33.0 && !"F".equals(grade);

        ReportCard rc = reportCardRepository
                .findByExamIdAndStudentId(examId, studentId)
                .orElseGet(() -> ReportCard.builder().examId(examId).studentId(studentId).build());

        rc.setTotalMarksObtained(obtained);
        rc.setTotalMaxMarks(max);
        rc.setPercentage(Math.round(pct * 100.0) / 100.0);
        rc.setOverallGrade(grade);
        rc.setPassed(passed);
        if (teacherRemarks != null) {
            rc.setTeacherRemarks(teacherRemarks);
        }
        return reportCardRepository.save(rc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportCard> list(Long examId, Long studentId) {
        if (examId != null && studentId != null) {
            return reportCardRepository.findByExamIdAndStudentId(examId, studentId)
                    .map(List::of)
                    .orElseGet(List::of);
        }
        if (examId != null) {
            return reportCardRepository.findByExamId(examId);
        }
        if (studentId != null) {
            return reportCardRepository.findByStudentId(studentId);
        }
        return reportCardRepository.findAll();
    }
}