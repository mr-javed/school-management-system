package com.school.backend.features.attendance.service;

import com.school.backend.features.attendance.dto.AttendanceDtos.BulkStudentAttendanceRequest;
import com.school.backend.features.attendance.dto.AttendanceDtos.StaffAttendanceRequest;
import com.school.backend.features.attendance.entity.AttendanceApprovalStatus;
import com.school.backend.features.attendance.entity.StaffAttendance;
import com.school.backend.features.attendance.entity.StudentAttendance;
import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    List<StudentAttendance> markStudentAttendance(BulkStudentAttendanceRequest req);

    List<StudentAttendance> listStudentAttendance(Long studentId, Long classId, LocalDate date);

    StudentAttendance approveStudentAttendance(Long id, AttendanceApprovalStatus approvalStatus);

    StaffAttendance markStaffAttendance(StaffAttendanceRequest req);

    List<StaffAttendance> listStaffAttendance(Long staffId, LocalDate date);
}