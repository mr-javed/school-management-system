package com.school.backend.features.attendance.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.attendance.dto.AttendanceDtos.BulkStudentAttendanceRequest;
import com.school.backend.features.attendance.dto.AttendanceDtos.StaffAttendanceRequest;
import com.school.backend.features.attendance.entity.AttendanceApprovalStatus;
import com.school.backend.features.attendance.entity.StaffAttendance;
import com.school.backend.features.attendance.entity.StudentAttendance;
import com.school.backend.features.attendance.service.AttendanceService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/students/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER','CLASS_REP')")
    public ApiResponse<List<StudentAttendance>> markStudents(
            @Valid @RequestBody BulkStudentAttendanceRequest request) {
        return ApiResponse.ok(
                "Student attendance saved", attendanceService.markStudentAttendance(request));
    }

    @GetMapping("/students")
    public ApiResponse<List<StudentAttendance>> listStudents(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate date) {
        return ApiResponse.ok(
                attendanceService.listStudentAttendance(studentId, classId, date));
    }

    @PatchMapping("/students/{id}/approval")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<StudentAttendance> approveStudent(
            @PathVariable Long id, @RequestParam AttendanceApprovalStatus status) {
        return ApiResponse.ok(
                "Attendance approval updated",
                attendanceService.approveStudentAttendance(id, status));
    }

    @PostMapping("/staff")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<StaffAttendance> markStaff(
            @Valid @RequestBody StaffAttendanceRequest request) {
        return ApiResponse.ok(
                "Staff attendance saved", attendanceService.markStaffAttendance(request));
    }

    @GetMapping("/staff")
    public ApiResponse<List<StaffAttendance>> listStaff(
            @RequestParam(required = false) Long staffId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate date) {
        return ApiResponse.ok(attendanceService.listStaffAttendance(staffId, date));
    }
}