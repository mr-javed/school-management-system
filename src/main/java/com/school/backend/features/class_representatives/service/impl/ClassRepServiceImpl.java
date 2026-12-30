package com.school.backend.features.class_representatives.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.class_representatives.dto.ClassRepDtos.AssignCrRequest;
import com.school.backend.features.class_representatives.dto.ClassRepDtos.DailyReportRequest;
import com.school.backend.features.class_representatives.dto.ClassRepDtos.IssueTicketRequest;
import com.school.backend.features.class_representatives.entity.ClassRepresentative;
import com.school.backend.features.class_representatives.entity.CrDailyReport;
import com.school.backend.features.class_representatives.entity.CrIssueTicket;
import com.school.backend.features.class_representatives.repository.ClassRepRepository;
import com.school.backend.features.class_representatives.repository.CrDailyReportRepository;
import com.school.backend.features.class_representatives.repository.CrIssueTicketRepository;
import com.school.backend.features.class_representatives.service.ClassRepService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClassRepServiceImpl implements ClassRepService {

    private final ClassRepRepository classRepRepository;
    private final CrDailyReportRepository dailyReportRepository;
    private final CrIssueTicketRepository issueTicketRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ClassRepresentative> listReps(Long classId) {
        return classId != null
                ? classRepRepository.findByClassId(classId)
                : classRepRepository.findAll();
    }

    @Override
    @Transactional
    public ClassRepresentative assignRep(AssignCrRequest req) {
        return classRepRepository.save(ClassRepresentative.builder()
                .studentId(req.getStudentId())
                .studentName(req.getStudentName())
                .userId(req.getUserId())
                .classId(req.getClassId())
                .sectionId(req.getSectionId())
                .classLabel(req.getClassLabel())
                .active(true)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrDailyReport> listDailyReports(Long classId) {
        return classId != null
                ? dailyReportRepository.findByClassIdOrderByReportDateDesc(classId)
                : dailyReportRepository.findAll();
    }

    @Override
    @Transactional
    public CrDailyReport submitDailyReport(DailyReportRequest req) {
        return dailyReportRepository.save(CrDailyReport.builder()
                .crId(req.getCrId())
                .classId(req.getClassId())
                .sectionId(req.getSectionId())
                .reportDate(req.getReportDate() != null ? req.getReportDate() : LocalDate.now())
                .presentCount(req.getPresentCount())
                .absentCount(req.getAbsentCount())
                .summary(req.getSummary().trim())
                .pendingTopics(req.getPendingTopics())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrIssueTicket> listTickets(Long classId) {
        return classId != null
                ? issueTicketRepository.findByClassIdOrderByIdDesc(classId)
                : issueTicketRepository.findAll();
    }

    @Override
    @Transactional
    public CrIssueTicket createTicket(IssueTicketRequest req) {
        return issueTicketRepository.save(CrIssueTicket.builder()
                .crId(req.getCrId())
                .classId(req.getClassId())
                .sectionId(req.getSectionId())
                .title(req.getTitle().trim())
                .category(req.getCategory() != null ? req.getCategory() : "ACADEMIC")
                .priority(req.getPriority() != null ? req.getPriority() : "NORMAL")
                .description(req.getDescription().trim())
                .status("OPEN")
                .build());
    }

    @Override
    @Transactional
    public CrIssueTicket updateTicketStatus(Long id, String status, String resolutionNotes) {
        CrIssueTicket ticket = issueTicketRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CR issue ticket not found: " + id));
        ticket.setStatus(status.trim().toUpperCase());
        if (resolutionNotes != null) {
            ticket.setResolutionNotes(resolutionNotes);
        }
        return issueTicketRepository.save(ticket);
    }
}