package com.school.backend.features.attendance.repository;

import com.school.backend.features.attendance.entity.LeaveRequest;
import com.school.backend.features.attendance.entity.LeaveStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByStatusOrderByIdDesc(LeaveStatus status);

    List<LeaveRequest> findAllByOrderByIdDesc();

    List<LeaveRequest> findByApplicantTypeIgnoreCaseAndApplicantIdOrderByIdDesc(
            String applicantType, Long applicantId);
}