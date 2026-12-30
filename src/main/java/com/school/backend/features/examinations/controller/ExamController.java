package com.school.backend.features.examinations.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.examinations.dto.ExamDtos.BulkMarksRequest;
import com.school.backend.features.examinations.dto.ExamDtos.ExamRequest;
import com.school.backend.features.examinations.dto.ExamDtos.GradeScaleRequest;
import com.school.backend.features.examinations.dto.ExamDtos.ScheduleRequest;
import com.school.backend.features.examinations.entity.Exam;
import com.school.backend.features.examinations.entity.ExamMark;
import com.school.backend.features.examinations.entity.ExamSchedule;
import com.school.backend.features.examinations.entity.GradeScale;
import com.school.backend.features.examinations.service.ExamService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/examinations")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @GetMapping("/exams")
    public ApiResponse<List<Exam>> listExams(@RequestParam(required = false) Long classId) {
        return ApiResponse.ok(examService.listExams(classId));
    }

    @GetMapping("/exams/{id}")
    public ApiResponse<Exam> getExam(@PathVariable Long id) {
        return ApiResponse.ok(examService.getExam(id));
    }

    @PostMapping("/exams")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<Exam> createExam(@Valid @RequestBody ExamRequest request) {
        return ApiResponse.ok("Exam created", examService.createExam(request));
    }

    @PutMapping("/exams/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<Exam> updateExam(
            @PathVariable Long id, @Valid @RequestBody ExamRequest request) {
        return ApiResponse.ok("Exam updated", examService.updateExam(id, request));
    }

    @PatchMapping("/exams/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Exam> approveExam(@PathVariable Long id) {
        return ApiResponse.ok("Exam approved", examService.approveExam(id));
    }

    @DeleteMapping("/exams/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Void> deleteExam(@PathVariable Long id) {
        examService.deleteExam(id);
        return ApiResponse.ok("Exam deleted", null);
    }

    @GetMapping("/exams/{examId}/schedules")
    public ApiResponse<List<ExamSchedule>> schedules(@PathVariable Long examId) {
        return ApiResponse.ok(examService.schedules(examId));
    }

    @PostMapping("/exams/{examId}/schedules")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<ExamSchedule> addSchedule(
            @PathVariable Long examId, @Valid @RequestBody ScheduleRequest request) {
        return ApiResponse.ok("Schedule added", examService.addSchedule(examId, request));
    }

    @PostMapping("/marks/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<List<ExamMark>> saveBulkMarks(
            @Valid @RequestBody BulkMarksRequest request) {
        return ApiResponse.ok("Marks saved", examService.saveBulkMarks(request));
    }

    @GetMapping("/marks")
    public ApiResponse<List<ExamMark>> marks(
            @RequestParam(required = false) Long examId,
            @RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(examService.marks(examId, studentId));
    }

    @GetMapping("/grade-scales")
    public ApiResponse<List<GradeScale>> gradeScales() {
        return ApiResponse.ok(examService.gradeScales());
    }

    @PostMapping("/grade-scales")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<GradeScale> addGradeScale(@Valid @RequestBody GradeScaleRequest request) {
        return ApiResponse.ok("Grade scale saved", examService.addGradeScale(request));
    }
}