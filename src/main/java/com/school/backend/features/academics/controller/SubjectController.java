package com.school.backend.features.academics.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.academics.dto.AcademicDtos.SubjectMappingRequest;
import com.school.backend.features.academics.dto.AcademicDtos.SubjectMappingView;
import com.school.backend.features.academics.dto.AcademicDtos.SubjectRequest;
import com.school.backend.features.academics.entity.Subject;
import com.school.backend.features.academics.service.AcademicStructureService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/v1/academics")
@RequiredArgsConstructor
public class SubjectController {

    private final AcademicStructureService academicStructureService;

    @GetMapping("/subjects")
    public ApiResponse<List<Subject>> listSubjects() {
        return ApiResponse.ok(academicStructureService.listSubjects());
    }

    @PostMapping("/subjects")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Subject> createSubject(@Valid @RequestBody SubjectRequest request) {
        return ApiResponse.ok("Subject created", academicStructureService.createSubject(request));
    }

    @PutMapping("/subjects/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Subject> updateSubject(
            @PathVariable Long id, @Valid @RequestBody SubjectRequest request) {
        return ApiResponse.ok("Subject updated", academicStructureService.updateSubject(id, request));
    }

    @DeleteMapping("/subjects/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> deleteSubject(@PathVariable Long id) {
        academicStructureService.deleteSubject(id);
        return ApiResponse.ok("Subject deleted", null);
    }

    @GetMapping("/mappings")
    public ApiResponse<List<SubjectMappingView>> listMappings(
            @RequestParam(required = false) Long classId) {
        return ApiResponse.ok(academicStructureService.listMappings(classId));
    }

    @PostMapping("/mappings")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<SubjectMappingView> createMapping(
            @Valid @RequestBody SubjectMappingRequest request) {
        return ApiResponse.ok("Mapping created", academicStructureService.createMapping(request));
    }

    @DeleteMapping("/mappings/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Void> deleteMapping(@PathVariable Long id) {
        academicStructureService.deleteMapping(id);
        return ApiResponse.ok("Mapping deleted", null);
    }
}