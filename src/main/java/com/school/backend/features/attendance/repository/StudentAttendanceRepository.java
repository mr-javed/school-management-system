package com.school.backend.features.attendance.repository;

import com.school.backend.features.attendance.entity.StudentAttendance;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentAttendanceRepository extends JpaRepository<StudentAttendance, Long> {
    Optional<StudentAttendance> findByStudentIdAndAttendanceDate(Long studentId, LocalDate attendanceDate);

    List<StudentAttendance> findByStudentId(Long studentId);

    List<StudentAttendance> findByStudentIdOrderByAttendanceDateDesc(Long studentId);

    List<StudentAttendance> findByClassIdAndAttendanceDate(Long classId, LocalDate attendanceDate);

    List<StudentAttendance> findByAttendanceDate(LocalDate attendanceDate);
}