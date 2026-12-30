package com.school.backend.features.class_representatives.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.class_representatives.dto.ClassRepDtos.AssignCrRequest;
import com.school.backend.features.class_representatives.dto.ClassRepDtos.DailyReportRequest;
import com.school.backend.features.class_representatives.dto.ClassRepDtos.IssueTicketRequest;
import com.school.backend.features.class_representatives.entity.ClassRepresentative;
import com.school.backend.features.class_representatives.entity.CrDailyReport;
import com.school.backend.features.class_representatives.entity.CrIssueTicket;
import com.school.backend.features.class_representatives.service.ClassRepService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/class-representatives")
@RequiredArgsConstructor
public class ClassRepController {

    private final ClassRepService classRepService;

    @GetMapping
    public ApiResponse<List<ClassRepresentative>> listReps(
            @RequestParam(required = false) Long classId) {
        return ApiResponse.ok(classRepService.listReps(classId));
    }

    @PostMapping("/assign")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<ClassRepresentative> assignRep(
            @Valid @RequestBody AssignCrRequest request) {
        return ApiResponse.ok("Class representative assigned", classRepService.assignRep(request));
    }

    @GetMapping("/daily-reports")
    public ApiResponse<List<CrDailyReport>> listDailyReports(
            @RequestParam(required = false) Long classId) {
        return ApiResponse.ok(classRepService.listDailyReports(classId));
    }

    @PostMapping("/daily-reports")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER','CLASS_REP')")
    public ApiResponse<CrDailyReport> submitDailyReport(
            @Valid @RequestBody DailyReportRequest request) {
        return ApiResponse.ok(
                "Daily report submitted", classRepService.submitDailyReport(request));
    }

    @GetMapping("/tickets")
    public ApiResponse<List<CrIssueTicket>> listTickets(
            @RequestParam(required = false) Long classId) {
        return ApiResponse.ok(classRepService.listTickets(classId));
    }

    @PostMapping("/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER','CLASS_REP','STUDENT')")
    public ApiResponse<CrIssueTicket> createTicket(
            @Valid @RequestBody IssueTicketRequest request) {
        return ApiResponse.ok("Issue ticket created", classRepService.createTicket(request));
    }

    @PatchMapping("/tickets/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<CrIssueTicket> updateTicketStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String notes) {
        return ApiResponse.ok(
                "Ticket status updated", classRepService.updateTicketStatus(id, status, notes));
    }
}