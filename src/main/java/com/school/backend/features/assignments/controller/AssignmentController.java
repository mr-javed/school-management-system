package com.school.backend.features.assignments.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.assignments.dto.AssignmentDtos.GradeRequest;
import com.school.backend.features.assignments.dto.AssignmentDtos.Request;
import com.school.backend.features.assignments.dto.AssignmentDtos.Response;
import com.school.backend.features.assignments.dto.AssignmentDtos.SubmissionView;
import com.school.backend.features.assignments.dto.AssignmentDtos.SubmitRequest;
import com.school.backend.features.assignments.service.AssignmentService;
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
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @GetMapping
    public ApiResponse<List<Response>> list(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long teacherId) {
        return ApiResponse.ok(assignmentService.list(classId, teacherId));
    }

    @GetMapping("/{id}")
    public ApiResponse<Response> get(@PathVariable Long id) {
        return ApiResponse.ok(assignmentService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<Response> create(@Valid @RequestBody Request request) {
        return ApiResponse.ok("Assignment created", assignmentService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<Response> update(
            @PathVariable Long id, @Valid @RequestBody Request request) {
        return ApiResponse.ok("Assignment updated", assignmentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        assignmentService.delete(id);
        return ApiResponse.ok("Assignment deleted", null);
    }

    @PostMapping("/{id}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SubmissionView> submit(
            @PathVariable Long id, @Valid @RequestBody SubmitRequest request) {
        return ApiResponse.ok("Submission recorded", assignmentService.submit(id, request));
    }

    @GetMapping("/{id}/submissions")
    public ApiResponse<List<SubmissionView>> byAssignment(@PathVariable Long id) {
        return ApiResponse.ok(assignmentService.submissions(id, null));
    }

    @GetMapping("/submissions")
    public ApiResponse<List<SubmissionView>> submissions(
            @RequestParam(required = false) Long assignmentId,
            @RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(assignmentService.submissions(assignmentId, studentId));
    }

    @PatchMapping("/submissions/{submissionId}/grade")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<SubmissionView> grade(
            @PathVariable Long submissionId, @Valid @RequestBody GradeRequest request) {
        return ApiResponse.ok("Submission graded", assignmentService.grade(submissionId, request));
    }
}