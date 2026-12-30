package com.school.backend.features.examinations.controller;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.common.export.PdfGeneratorService;
import com.school.backend.features.examinations.entity.ExamMark;
import com.school.backend.features.examinations.entity.ReportCard;
import com.school.backend.features.examinations.repository.ExamMarkRepository;
import com.school.backend.features.examinations.repository.ReportCardRepository;
import com.school.backend.features.school_profile.repository.SchoolProfileRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/results")
@RequiredArgsConstructor
public class ReportCardPdfController {

    private final ReportCardRepository reportCardRepository;
    private final ExamMarkRepository examMarkRepository;
    private final SchoolProfileRepository schoolProfileRepository;
    private final PdfGeneratorService pdfGeneratorService;

    @GetMapping("/{reportCardId}/pdf")
    public ResponseEntity<byte[]> downloadReportCardPdf(@PathVariable Long reportCardId) {
        ReportCard rc = reportCardRepository.findById(reportCardId)
                .orElseThrow(() -> new ResourceNotFoundException("Report card not found: " + reportCardId));

        String schoolName = schoolProfileRepository.findAll().stream()
                .findFirst()
                .map(p -> p.getName())
                .orElse("School Management System");

        List<ExamMark> marks = examMarkRepository.findByExamIdAndStudentId(rc.getExamId(), rc.getStudentId());

        StringBuilder body = new StringBuilder("Subject-wise Performance:\n\n");
        for (ExamMark m : marks) {
            body.append(String.format(
                    "Subject #%d | Theory: %.1f/%.1f | Practical: %.1f/%.1f | Total: %.1f/%.1f | Grade: %s%n",
                    m.getSubjectId(),
                    m.getTheoryMarks(), m.getMaxTheoryMarks(),
                    m.getPracticalMarks(), m.getMaxPracticalMarks(),
                    m.getMarksObtained(), m.getMaxMarks(),
                    m.getGrade() != null ? m.getGrade() : "-"));
        }

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Student ID", String.valueOf(rc.getStudentId()));
        meta.put("Exam ID", String.valueOf(rc.getExamId()));
        meta.put("Total Marks", rc.getTotalMarksObtained() + " / " + rc.getTotalMaxMarks());
        meta.put("Percentage", String.format("%.2f%%", rc.getPercentage()));
        meta.put("Overall Grade", rc.getOverallGrade());
        meta.put("Remarks", rc.getTeacherRemarks() != null ? rc.getTeacherRemarks() : "Keep up the good work.");

        byte[] pdf = pdfGeneratorService.generateDocumentPdf(
                schoolName,
                "STUDENT REPORT CARD",
                "RC-" + rc.getId(),
                body.toString(),
                meta,
                null,
                "Class Teacher / Principal Signature");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report-card-" + reportCardId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}