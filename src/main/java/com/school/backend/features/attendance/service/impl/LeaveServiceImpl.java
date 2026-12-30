package com.school.backend.features.attendance.service.impl;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.academics.entity.AcademicYear;
import com.school.backend.features.academics.repository.AcademicYearRepository;
import com.school.backend.features.attendance.dto.AttendanceDtos.LeaveDecisionRequest;
import com.school.backend.features.attendance.dto.AttendanceDtos.LeaveRequestCreate;
import com.school.backend.features.attendance.entity.LeaveBalance;
import com.school.backend.features.attendance.entity.LeaveRequest;
import com.school.backend.features.attendance.entity.LeaveStatus;
import com.school.backend.features.attendance.repository.LeaveBalanceRepository;
import com.school.backend.features.attendance.repository.LeaveRequestRepository;
import com.school.backend.features.attendance.service.LeaveService;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final AcademicYearRepository academicYearRepository;

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequest> listLeaves(LeaveStatus status) {
        return (status != null)
                ? leaveRequestRepository.findByStatusOrderByIdDesc(status)
                : leaveRequestRepository.findAllByOrderByIdDesc();
    }

    @Override
    @Transactional
    public LeaveRequest createLeave(LeaveRequestCreate req) {
        if (req.getEndDate().isBefore(req.getStartDate())) {
            throw new BusinessRuleException("Leave end date cannot be before start date");
        }
        LeaveRequest leave = LeaveRequest.builder()
                .applicantType(req.getApplicantType().trim().toUpperCase())
                .applicantId(req.getApplicantId())
                .applicantName(req.getApplicantName())
                .leaveType(req.getLeaveType().trim())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .reason(req.getReason().trim())
                .status(LeaveStatus.PENDING)
                .build();
        return leaveRequestRepository.save(leave);
    }

    @Override
    @Transactional
    public LeaveRequest decideLeave(Long id, LeaveDecisionRequest req) {
        LeaveRequest leave = leaveRequestRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + id));

        LeaveStatus previousStatus = leave.getStatus();
        LeaveStatus nextStatus = req.getStatus();
        leave.setStatus(nextStatus);
        if (req.getReviewerComments() != null) {
            leave.setReviewerComments(req.getReviewerComments());
        }
        LeaveRequest saved = leaveRequestRepository.save(leave);

        if (previousStatus != nextStatus) {
            int days = (int) (ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1);
            if (previousStatus != LeaveStatus.APPROVED && nextStatus == LeaveStatus.APPROVED) {
                adjustLeaveBalance(leave, days);
            } else if (previousStatus == LeaveStatus.APPROVED && nextStatus != LeaveStatus.APPROVED) {
                adjustLeaveBalance(leave, -days);
            }
        }
        return saved;
    }

    private void adjustLeaveBalance(LeaveRequest leave, int deltaDays) {
        Long currentYearId = academicYearRepository.findByCurrentYearTrue()
                .map(AcademicYear::getId)
                .orElse(null);

        LeaveBalance balance = null;
        if (currentYearId != null) {
            balance = leaveBalanceRepository
                    .findByApplicantTypeIgnoreCaseAndApplicantIdAndLeaveTypeIgnoreCaseAndAcademicYearId(
                            leave.getApplicantType(),
                            leave.getApplicantId(),
                            leave.getLeaveType(),
                            currentYearId)
                    .orElse(null);
        }
        if (balance == null) {
            balance = leaveBalanceRepository
                    .findByApplicantTypeIgnoreCaseAndApplicantId(
                            leave.getApplicantType(), leave.getApplicantId())
                    .stream()
                    .filter(b -> b.getLeaveType().equalsIgnoreCase(leave.getLeaveType()))
                    .findFirst()
                    .orElse(null);
        }
        if (balance != null) {
            int updatedUsed = Math.max(0, balance.getUsedDays() + deltaDays);
            balance.setUsedDays(updatedUsed);
            leaveBalanceRepository.save(balance);
        }
    }
}