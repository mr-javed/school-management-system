package com.school.backend.features.students.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.students.dto.StudentBulkPromotionDtos.BulkPromotionRequest;
import com.school.backend.features.students.dto.StudentBulkPromotionDtos.SectionTransferRequest;
import com.school.backend.features.students.entity.StudentProfile;
import com.school.backend.features.students.service.StudentBulkAndPromotionService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentBulkPromotionController {

    private final StudentBulkAndPromotionService service;

    @GetMapping("/export/excel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ResponseEntity<byte[]> exportExcel(@RequestParam(required = false) Long classId) {
        byte[] bytes = service.exportStudentsExcel(classId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=students.xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    @PostMapping(value = "/import/csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<Map<String, Object>> importCsv(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("Import completed", service.importStudentsCsv(file));
    }

    @PostMapping("/promote")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Map<String, Object>> promote(@Valid @RequestBody BulkPromotionRequest request) {
        return ApiResponse.ok("Students promoted", service.promoteStudents(request));
    }

    @PatchMapping("/{id}/transfer-section")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<StudentProfile> transferSection(
            @PathVariable Long id,
            @Valid @RequestBody SectionTransferRequest request) {
        return ApiResponse.ok("Section transferred", service.transferSection(id, request));
    }
}
