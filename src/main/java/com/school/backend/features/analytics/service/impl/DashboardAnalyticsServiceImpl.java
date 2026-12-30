package com.school.backend.features.analytics.service.impl;

import com.school.backend.features.academics.repository.SchoolClassRepository;
import com.school.backend.features.academics.repository.SubjectRepository;
import com.school.backend.features.admissions.entity.AdmissionStatus;
import com.school.backend.features.admissions.entity.EnquiryStatus;
import com.school.backend.features.admissions.repository.AdmissionApplicationRepository;
import com.school.backend.features.admissions.repository.AdmissionEnquiryRepository;
import com.school.backend.features.analytics.dto.AnalyticsDtos.Response;
import com.school.backend.features.analytics.service.DashboardAnalyticsService;
import com.school.backend.features.attendance.entity.AttendanceStatus;
import com.school.backend.features.attendance.entity.StudentAttendance;
import com.school.backend.features.attendance.repository.StudentAttendanceRepository;
import com.school.backend.features.fees.entity.StudentFeeInvoice;
import com.school.backend.features.fees.repository.FeeInvoiceRepository;
import com.school.backend.features.staff.repository.StaffRepository;
import com.school.backend.features.students.entity.StudentStatus;
import com.school.backend.features.students.repository.StudentRepository;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardAnalyticsServiceImpl implements DashboardAnalyticsService {

    private final StudentRepository studentRepository;
    private final StaffRepository staffRepository;
    private final SchoolClassRepository classRepository;
    private final SubjectRepository subjectRepository;
    private final AdmissionEnquiryRepository enquiryRepository;
    private final AdmissionApplicationRepository applicationRepository;
    private final FeeInvoiceRepository invoiceRepository;
    private final StudentAttendanceRepository attendanceRepository;

    @Override
    @Transactional(readOnly = true)
    public Response getOverview() {
        long totalStudents = studentRepository.count();
        long activeStudents = studentRepository.findAll().stream()
                .filter(s -> s.getStatus() == StudentStatus.ACTIVE)
                .count();
        long totalStaff = staffRepository.count();
        long totalClasses = classRepository.count();
        long totalSubjects = subjectRepository.count();

        long openEnquiries = enquiryRepository.findAll().stream()
                .filter(e -> e.getStatus() == EnquiryStatus.NEW
                        || e.getStatus() == EnquiryStatus.FOLLOW_UP)
                .count();
        long pendingApps = applicationRepository.findAll().stream()
                .filter(a -> a.getStatus() == AdmissionStatus.SUBMITTED
                        || a.getStatus() == AdmissionStatus.UNDER_REVIEW)
                .count();

        List<StudentFeeInvoice> invoices = invoiceRepository.findAll();
        BigDecimal billed = invoices.stream()
                .map(StudentFeeInvoice::getTotalAmount)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal collected = invoices.stream()
                .map(StudentFeeInvoice::getPaidAmount)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal balance = invoices.stream()
                .map(StudentFeeInvoice::getBalanceAmount)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<AttendanceStatus, Long> counts = new EnumMap<>(AttendanceStatus.class);
        for (AttendanceStatus st : AttendanceStatus.values()) {
            counts.put(st, 0L);
        }
        for (StudentAttendance a : attendanceRepository.findAll()) {
            if (a.getStatus() != null) {
                counts.merge(a.getStatus(), 1L, Long::sum);
            }
        }
        Map<String, Long> attMap = new LinkedHashMap<>();
        for (AttendanceStatus st : AttendanceStatus.values()) {
            attMap.put(st.name(), counts.get(st));
        }

        return Response.builder()
                .totalStudents(totalStudents)
                .activeStudents(activeStudents)
                .totalStaff(totalStaff)
                .totalClasses(totalClasses)
                .totalSubjects(totalSubjects)
                .openEnquiries(openEnquiries)
                .pendingApplications(pendingApps)
                .totalFeeBilled(billed)
                .totalFeeCollected(collected)
                .pendingFeeBalance(balance)
                .attendanceSummary(attMap)
                .build();
    }
}