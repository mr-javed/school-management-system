package com.school.backend.features.ai_automation.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.export.ReportExporter;
import com.school.backend.common.export.ReportExporterRegistry;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.PromotionProposalRequest;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.ProposalReviewRequest;
import com.school.backend.features.ai_automation.entity.PromotionProposal;
import com.school.backend.features.ai_automation.scheduler.SchoolAutomationScheduler;
import com.school.backend.features.ai_automation.service.AiAutomationService;
import com.school.backend.features.ai_automation.service.DatabaseBackupService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/automation")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
public class AutomationController {

    private final AiAutomationService automationService;
    private final DatabaseBackupService backupService;
    private final SchoolAutomationScheduler scheduler;
    private final ReportExporterRegistry exporterRegistry;

    @GetMapping("/insights/summary")
    public ApiResponse<Map<String, Object>> insightsSummary() {
        return ApiResponse.ok(automationService.getInsightsSummary());
    }

    @GetMapping("/insights/export")
    public ResponseEntity<byte[]> exportInsights(@RequestParam(defaultValue = "PDF") String format) {
        return buildExportResponse(format);
    }

    @GetMapping("/insights/export/excel")
    public ResponseEntity<byte[]> exportInsightsExcel() {
        return buildExportResponse("XLSX");
    }

    @GetMapping("/insights/export/pdf")
    public ResponseEntity<byte[]> exportInsightsPdf() {
        return buildExportResponse("PDF");
    }

    @PostMapping("/promotions/propose")
    public ApiResponse<PromotionProposal> proposePromotion(
            Authentication auth,
            @Valid @RequestBody PromotionProposalRequest request) {
        return ApiResponse.ok("Promotion proposal created (awaiting approval)",
                automationService.proposePromotion(request, auth.getName()));
    }

    @GetMapping("/promotions")
    public ApiResponse<List<PromotionProposal>> listProposals(
            @RequestParam(required = false) String status) {
        return ApiResponse.ok(automationService.listProposals(status));
    }

    @PatchMapping("/promotions/{id}/approve")
    public ApiResponse<PromotionProposal> approveProposal(
            Authentication auth,
            @PathVariable Long id,
            @RequestBody(required = false) ProposalReviewRequest body) {
        return ApiResponse.ok("Promotion approved and executed",
                automationService.approveProposal(id, auth.getName(), body != null ? body.getRemarks() : null));
    }

    @PatchMapping("/promotions/{id}/reject")
    public ApiResponse<PromotionProposal> rejectProposal(
            Authentication auth,
            @PathVariable Long id,
            @RequestBody(required = false) ProposalReviewRequest body) {
        return ApiResponse.ok("Promotion proposal rejected",
                automationService.rejectProposal(id, auth.getName(), body != null ? body.getRemarks() : null));
    }

    @PostMapping("/backups/run")
    public ApiResponse<Map<String, Object>> runBackupNow() {
        return ApiResponse.ok("Backup executed", backupService.runBackup(true));
    }

    @GetMapping("/backups")
    public ApiResponse<List<Map<String, Object>>> listBackups() {
        return ApiResponse.ok(backupService.listBackups());
    }

    @PostMapping("/jobs/birthdays/run")
    public ApiResponse<Map<String, Integer>> triggerBirthdays() {
        return ApiResponse.ok("Birthday wishes triggered", Map.of("count", scheduler.sendDailyBirthdayWishes()));
    }

    @PostMapping("/jobs/fee-reminders/run")
    public ApiResponse<Map<String, Integer>> triggerFeeReminders() {
        return ApiResponse.ok("Fee reminders triggered", Map.of("count", scheduler.sendDailyFeeReminders()));
    }

    @PostMapping("/jobs/absence-alerts/run")
    public ApiResponse<Map<String, Integer>> triggerAbsenceAlerts() {
        return ApiResponse.ok("Absence alerts triggered", Map.of("count", scheduler.sendDailyAbsenceNotifications()));
    }

    @PostMapping("/jobs/attendance-summary/run")
    public ApiResponse<Map<String, Integer>> triggerAttendanceSummary() {
        return ApiResponse.ok("Attendance summary triggered", Map.of("count", scheduler.sendDailyAttendanceSummary()));
    }

    private ResponseEntity<byte[]> buildExportResponse(String format) {
        ReportExporter exporter = exporterRegistry.get(format);
        Map<String, Object> summary = automationService.getInsightsSummary();
        List<String> headers = List.of("Metric", "Value");
        List<List<String>> rows = summary.entrySet().stream()
                .map(e -> List.of(e.getKey(), String.valueOf(e.getValue())))
                .toList();
        byte[] payload = exporter.export("School Insights Report", headers, rows);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=school-insights" + exporter.fileExtension())
                .contentType(MediaType.parseMediaType(exporter.contentType()))
                .body(payload);
    }
}
