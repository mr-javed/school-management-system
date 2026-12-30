package com.school.backend.features.attendance.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.attendance.dto.AttendanceDtos.BulkStudentAttendanceRequest;
import com.school.backend.features.attendance.dto.AttendanceDtos.StaffAttendanceRequest;
import com.school.backend.features.attendance.dto.AttendanceDtos.StudentMarkItem;
import com.school.backend.features.attendance.entity.AttendanceApprovalStatus;
import com.school.backend.features.attendance.entity.StaffAttendance;
import com.school.backend.features.attendance.entity.StudentAttendance;
import com.school.backend.features.attendance.repository.StaffAttendanceRepository;
import com.school.backend.features.attendance.repository.StudentAttendanceRepository;
import com.school.backend.features.attendance.service.AttendanceService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final StudentAttendanceRepository studentAttendanceRepository;
    private final StaffAttendanceRepository staffAttendanceRepository;

    @Override
    @Transactional
    public List<StudentAttendance> markStudentAttendance(BulkStudentAttendanceRequest req) {
        List<StudentAttendance> savedList = new ArrayList<>();
        for (StudentMarkItem item : req.getRecords()) {
            StudentAttendance record = studentAttendanceRepository
                    .findByStudentIdAndAttendanceDate(item.getStudentId(), req.getAttendanceDate())
                    .orElseGet(() -> StudentAttendance.builder()
                            .studentId(item.getStudentId())
                            .attendanceDate(req.getAttendanceDate())
                            .build());

            record.setClassId(req.getClassId());
            record.setSectionId(req.getSectionId());
            record.setStatus(item.getStatus());
            if (item.getApprovalStatus() != null) {
                record.setApprovalStatus(item.getApprovalStatus());
            } else if (record.getApprovalStatus() == null) {
                record.setApprovalStatus(AttendanceApprovalStatus.APPROVED);
            }
            record.setRemarks(item.getRemarks());
            savedList.add(studentAttendanceRepository.save(record));
        }
        return savedList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentAttendance> listStudentAttendance(
            Long studentId, Long classId, LocalDate date) {
        if (studentId != null) {
            return studentAttendanceRepository.findByStudentIdOrderByAttendanceDateDesc(studentId);
        }
        if (classId != null && date != null) {
            return studentAttendanceRepository.findByClassIdAndAttendanceDate(classId, date);
        }
        if (date != null) {
            return studentAttendanceRepository.findByAttendanceDate(date);
        }
        if (classId != null) {
            return studentAttendanceRepository.findAll().stream()
                    .filter(a -> classId.equals(a.getClassId()))
                    .toList();
        }
        return studentAttendanceRepository.findAll();
    }

    @Override
    @Transactional
    public StudentAttendance approveStudentAttendance(Long id, AttendanceApprovalStatus approvalStatus) {
        StudentAttendance record = studentAttendanceRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found: " + id));
        record.setApprovalStatus(approvalStatus);
        return studentAttendanceRepository.save(record);
    }

    @Override
    @Transactional
    public StaffAttendance markStaffAttendance(StaffAttendanceRequest req) {
        StaffAttendance record = staffAttendanceRepository
                .findByStaffIdAndAttendanceDate(req.getStaffId(), req.getAttendanceDate())
                .orElseGet(() -> StaffAttendance.builder()
                        .staffId(req.getStaffId())
                        .attendanceDate(req.getAttendanceDate())
                        .build());
        record.setStatus(req.getStatus());
        record.setCheckInTime(req.getCheckInTime());
        record.setCheckOutTime(req.getCheckOutTime());
        record.setRemarks(req.getRemarks());
        return staffAttendanceRepository.save(record);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffAttendance> listStaffAttendance(Long staffId, LocalDate date) {
        if (staffId != null) {
            return staffAttendanceRepository.findByStaffIdOrderByAttendanceDateDesc(staffId);
        }
        if (date != null) {
            return staffAttendanceRepository.findByAttendanceDate(date);
        }
        return staffAttendanceRepository.findAll();
    }
}