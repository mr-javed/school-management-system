package com.school.backend.features.attendance.dto;

import com.school.backend.features.attendance.entity.AttendanceApprovalStatus;
import com.school.backend.features.attendance.entity.AttendanceStatus;
import com.school.backend.features.attendance.entity.LeaveStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.Builder;
import lombok.Data;

public class AttendanceDtos {

    @Data
    public static class StudentMarkItem {
        @NotNull private Long studentId;
        @NotNull private AttendanceStatus status;
        private AttendanceApprovalStatus approvalStatus;
        private String remarks;
    }

    @Data
    public static class BulkStudentAttendanceRequest {
        @NotNull private LocalDate attendanceDate;
        private Long classId;
        private Long sectionId;
        @NotNull private List<StudentMarkItem> records;
    }

    @Data
    public static class StaffAttendanceRequest {
        @NotNull private Long staffId;
        @NotNull private LocalDate attendanceDate;
        @NotNull private AttendanceStatus status;
        private LocalTime checkInTime;
        private LocalTime checkOutTime;
        private String remarks;
    }

    @Data
    public static class LeaveRequestCreate {
        @NotBlank private String applicantType;
        @NotNull private Long applicantId;
        private String applicantName;
        @NotBlank private String leaveType;
        @NotNull private LocalDate startDate;
        @NotNull private LocalDate endDate;
        @NotBlank private String reason;
    }

    @Data
    public static class LeaveDecisionRequest {
        @NotNull private LeaveStatus status;
        private String reviewerComments;
    }

    @Data
    @Builder
    public static class Request {
        private BulkStudentAttendanceRequest studentAttendance;
        private StaffAttendanceRequest staffAttendance;
        private LeaveRequestCreate leaveRequest;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String message;
    }
}