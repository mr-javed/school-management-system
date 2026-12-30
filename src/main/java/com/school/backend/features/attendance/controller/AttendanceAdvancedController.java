package com.school.backend.features.attendance.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.export.ReportExporter;
import com.school.backend.common.export.ReportExporterRegistry;
import com.school.backend.features.attendance.entity.AttendanceApprovalStatus;
import com.school.backend.features.attendance.entity.AttendanceStatus;
import com.school.backend.features.attendance.entity.LeaveBalance;
import com.school.backend.features.attendance.entity.StaffAttendance;
import com.school.backend.features.attendance.entity.StudentAttendance;
import com.school.backend.features.attendance.repository.LeaveBalanceRepository;
import com.school.backend.features.attendance.repository.StaffAttendanceRepository;
import com.school.backend.features.attendance.repository.StudentAttendanceRepository;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
public class AttendanceAdvancedController {

    private final StudentAttendanceRepository studentAttendanceRepository;
    private final StaffAttendanceRepository staffAttendanceRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final ReportExporterRegistry exporterRegistry;

    @Data
    public static class BiometricQrPunchRequest {
        private String personType; // STUDENT or STAFF
        private Long personId;
        private Long classId;
        private Long sectionId;
        private String source; // BIOMETRIC or QR
        private LocalDate date;
    }

    @PostMapping("/punch")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER','STAFF')")
    public ApiResponse<Map<String, Object>> biometricOrQrPunch(@RequestBody BiometricQrPunchRequest req) {
        LocalDate date = req.getDate() != null ? req.getDate() : LocalDate.now();
        String remark = "Marked via " + (req.getSource() != null ? req.getSource() : "QR");

        if ("STAFF".equalsIgnoreCase(req.getPersonType())) {
            StaffAttendance rec = staffAttendanceRepository
                    .findByStaffIdAndAttendanceDate(req.getPersonId(), date)
                    .orElseGet(() -> StaffAttendance.builder()
                            .staffId(req.getPersonId())
                            .attendanceDate(date)
                            .checkInTime(LocalTime.now())
                            .build());
            rec.setStatus(AttendanceStatus.PRESENT);
            if (rec.getCheckInTime() != null) {
                rec.setCheckOutTime(LocalTime.now());
            }
            rec.setRemarks(remark);
            staffAttendanceRepository.save(rec);
            return ApiResponse.ok("Staff punch recorded", Map.of("staffId", req.getPersonId(), "date", date));
        }

        StudentAttendance rec = studentAttendanceRepository
                .findByStudentIdAndAttendanceDate(req.getPersonId(), date)
                .orElseGet(() -> StudentAttendance.builder()
                        .studentId(req.getPersonId())
                        .attendanceDate(date)
                        .build());
        rec.setClassId(req.getClassId());
        rec.setSectionId(req.getSectionId());
        rec.setStatus(AttendanceStatus.PRESENT);
        rec.setApprovalStatus(AttendanceApprovalStatus.APPROVED);
        rec.setRemarks(remark);
        studentAttendanceRepository.save(rec);
        return ApiResponse.ok("Student punch recorded", Map.of("studentId", req.getPersonId(), "date", date));
    }

    @GetMapping("/students/export")
    public ResponseEntity<byte[]> exportAttendance(
            @RequestParam(defaultValue = "PDF") String format,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return buildExport(format, classId, date);
    }

    @GetMapping("/students/export/excel")
    public ResponseEntity<byte[]> exportAttendanceExcel(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return buildExport("XLSX", classId, date);
    }

    @GetMapping("/students/export/pdf")
    public ResponseEntity<byte[]> exportAttendancePdf(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return buildExport("PDF", classId, date);
    }

    @GetMapping("/leave-balances")
    public ApiResponse<List<LeaveBalance>> listBalances(
            @RequestParam String applicantType,
            @RequestParam Long applicantId) {
        return ApiResponse.ok(
                leaveBalanceRepository.findByApplicantTypeIgnoreCaseAndApplicantId(applicantType, applicantId));
    }

    @PostMapping("/leave-balances")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<LeaveBalance> upsertBalance(@Valid @RequestBody LeaveBalance payload) {
        LeaveBalance balance = leaveBalanceRepository
                .findByApplicantTypeIgnoreCaseAndApplicantIdAndLeaveTypeIgnoreCaseAndAcademicYearId(
                        payload.getApplicantType(),
                        payload.getApplicantId(),
                        payload.getLeaveType(),
                        payload.getAcademicYearId())
                .orElse(payload);
        balance.setTotalAllocated(payload.getTotalAllocated());
        balance.setUsedDays(payload.getUsedDays());
        return ApiResponse.ok("Leave balance saved", leaveBalanceRepository.save(balance));
    }

    private ResponseEntity<byte[]> buildExport(String format, Long classId, LocalDate date) {
        ReportExporter exporter = exporterRegistry.get(format);
        List<StudentAttendance> list = filterAttendance(classId, date);
        List<String> headers = List.of("Date", "Student ID", "Class ID", "Status", "Approval", "Remarks");
        List<List<String>> rows = list.stream()
                .map(a -> List.of(
                        a.getAttendanceDate().toString(),
                        String.valueOf(a.getStudentId()),
                        a.getClassId() != null ? String.valueOf(a.getClassId()) : "",
                        a.getStatus().name(),
                        a.getApprovalStatus().name(),
                        a.getRemarks() != null ? a.getRemarks() : ""))
                .toList();
        byte[] payload = exporter.export("Student Attendance Report", headers, rows);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=attendance-report" + exporter.fileExtension())
                .contentType(MediaType.parseMediaType(exporter.contentType()))
                .body(payload);
    }

    private List<StudentAttendance> filterAttendance(Long classId, LocalDate date) {
        if (classId != null && date != null) {
            return studentAttendanceRepository.findByClassIdAndAttendanceDate(classId, date);
        }
        if (date != null) {
            return studentAttendanceRepository.findByAttendanceDate(date);
        }
        return studentAttendanceRepository.findAll().stream()
                .filter(a -> classId == null || classId.equals(a.getClassId()))
                .toList();
    }
}
