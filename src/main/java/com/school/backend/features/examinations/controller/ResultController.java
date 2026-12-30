package com.school.backend.features.examinations.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.examinations.entity.ReportCard;
import com.school.backend.features.examinations.service.ReportCardService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/examinations/results")
@RequiredArgsConstructor
public class ResultController {

    private final ReportCardService reportCardService;

    @GetMapping
    public ApiResponse<List<ReportCard>> list(
            @RequestParam(required = false) Long examId,
            @RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(reportCardService.list(examId, studentId));
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<ReportCard> generate(
            @RequestParam Long examId,
            @RequestParam Long studentId,
            @RequestParam(required = false) String remarks) {
        return ApiResponse.ok(
                "Report card generated", reportCardService.generate(examId, studentId, remarks));
    }
}