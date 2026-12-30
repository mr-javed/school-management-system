package com.school.backend.features.students.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.dto.PageResponse;
import com.school.backend.features.students.dto.StudentDtos.DisciplineRequest;
import com.school.backend.features.students.dto.StudentDtos.DisciplineView;
import com.school.backend.features.students.dto.StudentDtos.DocumentRequest;
import com.school.backend.features.students.dto.StudentDtos.DocumentView;
import com.school.backend.features.students.dto.StudentDtos.EnrollmentRequest;
import com.school.backend.features.students.dto.StudentDtos.EnrollmentView;
import com.school.backend.features.students.dto.StudentDtos.GuardianRequest;
import com.school.backend.features.students.dto.StudentDtos.GuardianView;
import com.school.backend.features.students.dto.StudentDtos.Request;
import com.school.backend.features.students.dto.StudentDtos.Response;
import com.school.backend.features.students.dto.StudentDtos.TcRequest;
import com.school.backend.features.students.dto.StudentDtos.TcView;
import com.school.backend.features.students.entity.StudentStatus;
import com.school.backend.features.students.service.StudentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public ApiResponse<PageResponse<Response>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) StudentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(studentService.list(
                search, classId, status, PageRequest.of(page, size, Sort.by("id").descending())));
    }

    @GetMapping("/{id}")
    public ApiResponse<Response> get(@PathVariable Long id) {
        return ApiResponse.ok(studentService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<Response> create(@Valid @RequestBody Request request) {
        return ApiResponse.ok("Student created", studentService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF','TEACHER')")
    public ApiResponse<Response> update(
            @PathVariable Long id, @Valid @RequestBody Request request) {
        return ApiResponse.ok("Student updated", studentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ApiResponse.ok("Student deleted", null);
    }

    @GetMapping("/{id}/enrollments")
    public ApiResponse<List<EnrollmentView>> enrollments(@PathVariable Long id) {
        return ApiResponse.ok(studentService.enrollments(id));
    }

    @PostMapping("/{id}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<EnrollmentView> enroll(
            @PathVariable Long id, @Valid @RequestBody EnrollmentRequest request) {
        return ApiResponse.ok("Student enrolled", studentService.enroll(id, request));
    }

    @GetMapping("/{id}/guardians")
    public ApiResponse<List<GuardianView>> guardians(@PathVariable Long id) {
        return ApiResponse.ok(studentService.guardians(id));
    }

    @PostMapping("/{id}/guardians")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<GuardianView> addGuardian(
            @PathVariable Long id, @Valid @RequestBody GuardianRequest request) {
        return ApiResponse.ok("Guardian added", studentService.addGuardian(id, request));
    }

    @GetMapping("/discipline")
    public ApiResponse<List<DisciplineView>> allDisciplineLogs() {
        return ApiResponse.ok(studentService.disciplineLogs(null));
    }

    @GetMapping("/{id}/discipline")
    public ApiResponse<List<DisciplineView>> studentDisciplineLogs(@PathVariable Long id) {
        return ApiResponse.ok(studentService.disciplineLogs(id));
    }

    @PostMapping("/{id}/discipline")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER','MENTOR')")
    public ApiResponse<DisciplineView> addDisciplineLog(
            @PathVariable Long id, @Valid @RequestBody DisciplineRequest request) {
        return ApiResponse.ok(
                "Discipline log recorded", studentService.addDisciplineLog(id, request));
    }

    @GetMapping("/{id}/documents")
    public ApiResponse<List<DocumentView>> documents(@PathVariable Long id) {
        return ApiResponse.ok(studentService.documents(id));
    }

    @PostMapping("/{id}/documents")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<DocumentView> addDocument(
            @PathVariable Long id, @Valid @RequestBody DocumentRequest request) {
        return ApiResponse.ok("Document added", studentService.addDocument(id, request));
    }

    @PostMapping("/{id}/tc")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<TcView> issueTc(
            @PathVariable Long id, @Valid @RequestBody TcRequest request) {
        return ApiResponse.ok(
                "Transfer certificate issued", studentService.issueTransferCertificate(id, request));
    }
}