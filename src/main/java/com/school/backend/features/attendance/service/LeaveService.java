package com.school.backend.features.attendance.service;

import com.school.backend.features.attendance.dto.AttendanceDtos.LeaveDecisionRequest;
import com.school.backend.features.attendance.dto.AttendanceDtos.LeaveRequestCreate;
import com.school.backend.features.attendance.entity.LeaveRequest;
import com.school.backend.features.attendance.entity.LeaveStatus;
import java.util.List;

public interface LeaveService {

    List<LeaveRequest> listLeaves(LeaveStatus status);

    LeaveRequest createLeave(LeaveRequestCreate req);

    LeaveRequest decideLeave(Long id, LeaveDecisionRequest req);
}