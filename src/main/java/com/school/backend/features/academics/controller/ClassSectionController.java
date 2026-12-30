package com.school.backend.features.academics.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.academics.dto.AcademicDtos.ClassRequest;
import com.school.backend.features.academics.dto.AcademicDtos.SectionRequest;
import com.school.backend.features.academics.dto.AcademicDtos.SectionView;
import com.school.backend.features.academics.entity.SchoolClass;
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
public class ClassSectionController {

    private final AcademicStructureService academicStructureService;

    @GetMapping("/classes")
    public ApiResponse<List<SchoolClass>> listClasses() {
        return ApiResponse.ok(academicStructureService.listClasses());
    }

    @PostMapping("/classes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<SchoolClass> createClass(@Valid @RequestBody ClassRequest request) {
        return ApiResponse.ok("Class created", academicStructureService.createClass(request));
    }

    @PutMapping("/classes/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<SchoolClass> updateClass(
            @PathVariable Long id, @Valid @RequestBody ClassRequest request) {
        return ApiResponse.ok("Class updated", academicStructureService.updateClass(id, request));
    }

    @DeleteMapping("/classes/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> deleteClass(@PathVariable Long id) {
        academicStructureService.deleteClass(id);
        return ApiResponse.ok("Class deleted", null);
    }

    @GetMapping("/sections")
    public ApiResponse<List<SectionView>> listSections(@RequestParam(required = false) Long classId) {
        return ApiResponse.ok(academicStructureService.listSections(classId));
    }

    @PostMapping("/sections")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<SectionView> createSection(@Valid @RequestBody SectionRequest request) {
        return ApiResponse.ok("Section created", academicStructureService.createSection(request));
    }

    @PutMapping("/sections/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<SectionView> updateSection(
            @PathVariable Long id, @Valid @RequestBody SectionRequest request) {
        return ApiResponse.ok("Section updated", academicStructureService.updateSection(id, request));
    }

    @DeleteMapping("/sections/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> deleteSection(@PathVariable Long id) {
        academicStructureService.deleteSection(id);
        return ApiResponse.ok("Section deleted", null);
    }
}