package com.school.backend.features.attendance.repository;

import com.school.backend.features.attendance.entity.StaffAttendance;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffAttendanceRepository extends JpaRepository<StaffAttendance, Long> {
    Optional<StaffAttendance> findByStaffIdAndAttendanceDate(Long staffId, LocalDate attendanceDate);

    List<StaffAttendance> findByStaffIdOrderByAttendanceDateDesc(Long staffId);

    List<StaffAttendance> findByAttendanceDate(LocalDate attendanceDate);
}