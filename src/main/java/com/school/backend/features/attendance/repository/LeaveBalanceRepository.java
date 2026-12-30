package com.school.backend.features.attendance.repository;

import com.school.backend.features.attendance.entity.LeaveBalance;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {
    List<LeaveBalance> findByApplicantTypeIgnoreCaseAndApplicantId(String applicantType, Long applicantId);

    Optional<LeaveBalance> findByApplicantTypeIgnoreCaseAndApplicantIdAndLeaveTypeIgnoreCaseAndAcademicYearId(
            String applicantType, Long applicantId, String leaveType, Long academicYearId);
}