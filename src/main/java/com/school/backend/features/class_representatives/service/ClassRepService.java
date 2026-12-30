package com.school.backend.features.class_representatives.service;

import com.school.backend.features.class_representatives.dto.ClassRepDtos.AssignCrRequest;
import com.school.backend.features.class_representatives.dto.ClassRepDtos.DailyReportRequest;
import com.school.backend.features.class_representatives.dto.ClassRepDtos.IssueTicketRequest;
import com.school.backend.features.class_representatives.entity.ClassRepresentative;
import com.school.backend.features.class_representatives.entity.CrDailyReport;
import com.school.backend.features.class_representatives.entity.CrIssueTicket;
import java.util.List;

public interface ClassRepService {

    List<ClassRepresentative> listReps(Long classId);

    ClassRepresentative assignRep(AssignCrRequest req);

    List<CrDailyReport> listDailyReports(Long classId);

    CrDailyReport submitDailyReport(DailyReportRequest req);

    List<CrIssueTicket> listTickets(Long classId);

    CrIssueTicket createTicket(IssueTicketRequest req);

    CrIssueTicket updateTicketStatus(Long id, String status, String resolutionNotes);
}