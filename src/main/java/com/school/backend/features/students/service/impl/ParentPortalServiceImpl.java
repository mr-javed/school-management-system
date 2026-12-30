package com.school.backend.features.students.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.common.exception.UnauthorizedException;
import com.school.backend.features.attendance.entity.LeaveRequest;
import com.school.backend.features.attendance.entity.StudentAttendance;
import com.school.backend.features.attendance.repository.LeaveRequestRepository;
import com.school.backend.features.attendance.repository.StudentAttendanceRepository;
import com.school.backend.features.auth.entity.User;
import com.school.backend.features.auth.repository.UserRepository;
import com.school.backend.features.examinations.entity.ReportCard;
import com.school.backend.features.examinations.repository.ReportCardRepository;
import com.school.backend.features.fees.entity.StudentFeeInvoice;
import com.school.backend.features.fees.repository.FeeInvoiceRepository;
import com.school.backend.features.students.entity.ParentGuardian;
import com.school.backend.features.students.entity.StudentProfile;
import com.school.backend.features.students.repository.ParentGuardianRepository;
import com.school.backend.features.students.service.ParentPortalService;
import com.school.backend.features.transport.entity.StudentTransportAllocation;
import com.school.backend.features.transport.repository.StudentTransportRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ParentPortalServiceImpl implements ParentPortalService {

    private final UserRepository userRepository;
    private final ParentGuardianRepository parentGuardianRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final ReportCardRepository reportCardRepository;
    private final FeeInvoiceRepository feeInvoiceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final StudentTransportRepository transportRepository;

    @Override
    @Transactional(readOnly = true)
    public List<StudentProfile> getMyChildren(String parentEmail) {
        User parent = userRepository.findByEmailIgnoreCase(parentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + parentEmail));

        List<ParentGuardian> links = parentGuardianRepository.findByUserId(parent.getId());
        if (links.isEmpty()) {
            links = parentGuardianRepository.findByEmailIgnoreCase(parentEmail);
        }

        return links.stream()
                .map(ParentGuardian::getStudent)
                .distinct()
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getChildOverview(String parentEmail, Long studentId) {
        List<StudentProfile> children = getMyChildren(parentEmail);
        StudentProfile child = children.stream()
                .filter(s -> s.getId().equals(studentId))
                .findFirst()
                .orElseThrow(() -> new UnauthorizedException("You are not linked to student: " + studentId));

        List<StudentAttendance> attendance = attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(studentId);
        List<ReportCard> reportCards = reportCardRepository.findByStudentId(studentId);
        List<StudentFeeInvoice> invoices = feeInvoiceRepository.findByStudentIdOrderByIdDesc(studentId);
        List<LeaveRequest> leaves = leaveRequestRepository
                .findByApplicantTypeIgnoreCaseAndApplicantIdOrderByIdDesc("STUDENT", studentId);
        List<StudentTransportAllocation> transport = transportRepository.findByStudentId(studentId)
                .map(List::of)
                .orElseGet(List::of);

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("student", child);
        overview.put("attendance", attendance);
        overview.put("reportCards", reportCards);
        overview.put("feeInvoices", invoices);
        overview.put("leaveRequests", leaves);
        overview.put("transport", transport);
        return overview;
    }
}