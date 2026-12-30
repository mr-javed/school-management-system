package com.school.backend.features.ai_automation.service.impl;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.AcademicReportDraftRequest;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.AssistantRequest;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.PromotionProposalRequest;
import com.school.backend.features.ai_automation.dto.AiAutomationDtos.QuestionPaperDraftRequest;
import com.school.backend.features.ai_automation.entity.AiDraft;
import com.school.backend.features.ai_automation.entity.PromotionProposal;
import com.school.backend.features.ai_automation.repository.AiDraftRepository;
import com.school.backend.features.ai_automation.repository.PromotionProposalRepository;
import com.school.backend.features.ai_automation.service.AiAutomationService;
import com.school.backend.features.ai_automation.service.AiProviderService;
import com.school.backend.features.ai_automation.service.AiProviderService.AiResult;
import com.school.backend.features.attendance.entity.AttendanceStatus;
import com.school.backend.features.attendance.entity.StudentAttendance;
import com.school.backend.features.attendance.repository.StudentAttendanceRepository;
import com.school.backend.features.examinations.entity.ReportCard;
import com.school.backend.features.examinations.repository.ReportCardRepository;
import com.school.backend.features.fees.entity.PaymentStatus;
import com.school.backend.features.fees.entity.StudentFeeInvoice;
import com.school.backend.features.fees.repository.FeeInvoiceRepository;
import com.school.backend.features.students.dto.StudentBulkPromotionDtos.BulkPromotionRequest;
import com.school.backend.features.students.entity.StudentProfile;
import com.school.backend.features.students.entity.StudentStatus;
import com.school.backend.features.students.repository.StudentRepository;
import com.school.backend.features.students.service.StudentBulkAndPromotionService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AiAutomationServiceImpl implements AiAutomationService {

    private final AiProviderService aiProvider;
    private final AiDraftRepository draftRepository;
    private final PromotionProposalRepository proposalRepository;
    private final StudentRepository studentRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final ReportCardRepository reportCardRepository;
    private final FeeInvoiceRepository feeInvoiceRepository;
    private final StudentBulkAndPromotionService bulkPromotionService;

    @Override
    @Transactional
    public AiDraft askAssistant(AssistantRequest req, String userEmail) {
        Map<String, Object> snapshot = getInsightsSummary();
        String prompt = "You are a helpful School ERP assistant. School metrics snapshot: " + snapshot
                + "\nExtra context: " + (req.getContext() != null ? req.getContext() : "None")
                + "\nUser question: " + req.getQuestion();

        String fallback = "School ERP Assistant (offline template):\n"
                + "- Active students: " + snapshot.get("activeStudents") + "\n"
                + "- Today's attendance present: " + snapshot.get("todayPresent")
                + ", absent: " + snapshot.get("todayAbsent") + "\n"
                + "- Pending fee dues: INR " + snapshot.get("totalPendingFees") + "\n"
                + "Enable app.ai.enabled=true and configure provider credentials for live AI answers to: "
                + req.getQuestion();

        AiResult result = aiProvider.generate(prompt, fallback);
        return draftRepository.save(AiDraft.builder()
                .draftType("ASSISTANT")
                .title(req.getQuestion().length() > 180
                        ? req.getQuestion().substring(0, 180)
                        : req.getQuestion())
                .promptContext(req.getQuestion())
                .generatedContent(result.content())
                .requestedBy(userEmail)
                .providerModel(result.modelName())
                .liveAiUsed(result.liveAiUsed())
                .build());
    }

    @Override
    @Transactional
    public AiDraft analyzeStudentPerformance(Long studentId, String userEmail) {
        StudentProfile student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        String metrics = buildStudentMetricsSummary(student);
        String prompt = "Analyze this student's academic performance and give 3 actionable recommendations "
                + "for teachers and parents in plain, supportive language:\n" + metrics;

        String fallback = "Performance Summary for " + student.getFullName()
                + " (" + student.getAdmissionNumber() + ")\n" + metrics
                + "\nRecommendation: Review subjects below 60% and maintain attendance above 85%.";

        AiResult result = aiProvider.generate(prompt, fallback);
        return draftRepository.save(AiDraft.builder()
                .draftType("PERFORMANCE_ANALYSIS")
                .title("Performance Analysis - " + student.getFullName())
                .promptContext(metrics)
                .generatedContent(result.content())
                .studentId(studentId)
                .requestedBy(userEmail)
                .providerModel(result.modelName())
                .liveAiUsed(result.liveAiUsed())
                .build());
    }

    @Override
    @Transactional
    public AiDraft generateQuestionPaperDraft(QuestionPaperDraftRequest req, String userEmail) {
        String prompt = String.format(
                "Create a structured %s question paper draft in %s for Class %s, Subject: %s. "
                        + "Topics: %s. Total Marks: %d. Difficulty: %s. "
                        + "Include Section A (MCQs), Section B (Short Answer), and Section C (Long Answer).",
                req.getExamType(), req.getLanguage(), req.getClassName(), req.getSubjectName(),
                req.getTopics(), req.getTotalMarks(), req.getDifficulty());

        String fallback = String.format(
                "%s QUESTION PAPER DRAFT\nClass: %s | Subject: %s | Total Marks: %d | Difficulty: %s\n"
                        + "Topics: %s\n\n"
                        + "Section A: Multiple Choice Questions (20 Marks)\n"
                        + "Section B: Short Answer Questions (30 Marks)\n"
                        + "Section C: Long Answer Questions (50 Marks)\n\n"
                        + "(Enable app.ai.enabled=true to auto-populate questions.)",
                req.getExamType(), req.getClassName(), req.getSubjectName(),
                req.getTotalMarks(), req.getDifficulty(), req.getTopics());

        AiResult result = aiProvider.generate(prompt, fallback);
        return draftRepository.save(AiDraft.builder()
                .draftType("QUESTION_PAPER")
                .title(req.getClassName() + " - " + req.getSubjectName() + " (" + req.getExamType() + ")")
                .promptContext(prompt)
                .generatedContent(result.content())
                .className(req.getClassName())
                .subjectName(req.getSubjectName())
                .requestedBy(userEmail)
                .providerModel(result.modelName())
                .liveAiUsed(result.liveAiUsed())
                .build());
    }

    @Override
    @Transactional
    public AiDraft generateAcademicReportDraft(AcademicReportDraftRequest req, String userEmail) {
        StudentProfile student = studentRepository.findById(req.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + req.getStudentId()));

        String metrics = buildStudentMetricsSummary(student);
        String prompt = "Draft a warm, constructive report card narrative in " + req.getLanguage()
                + " for term '" + req.getTerm() + "'.\n" + metrics
                + "\nTeacher notes: " + (req.getTeacherNotes() != null ? req.getTeacherNotes() : "None");

        String fallback = student.getFullName() + " (" + req.getTerm() + " Draft Remark)\n"
                + metrics + "\nTeacher Notes: " + (req.getTeacherNotes() != null ? req.getTeacherNotes() : "N/A")
                + "\nDraft Remark: Steady participation observed this term. Continued practice is encouraged.";

        AiResult result = aiProvider.generate(prompt, fallback);
        return draftRepository.save(AiDraft.builder()
                .draftType("ACADEMIC_REPORT")
                .title("Report Draft - " + student.getFullName() + " (" + req.getTerm() + ")")
                .promptContext(prompt)
                .generatedContent(result.content())
                .studentId(req.getStudentId())
                .requestedBy(userEmail)
                .providerModel(result.modelName())
                .liveAiUsed(result.liveAiUsed())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiDraft> listDrafts(String draftType, Long studentId) {
        if (studentId != null) {
            return draftRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        }
        if (draftType != null && !draftType.isBlank()) {
            return draftRepository.findByDraftTypeIgnoreCaseOrderByCreatedAtDesc(draftType);
        }
        return draftRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public AiDraft getDraft(Long id) {
        return draftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AI draft not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getInsightsSummary() {
        LocalDate today = LocalDate.now();
        List<StudentProfile> students = studentRepository.findAll();
        long activeStudents = students.stream()
                .filter(s -> s.getStatus() == StudentStatus.ACTIVE)
                .count();

        List<StudentAttendance> todayAttendance = attendanceRepository.findByAttendanceDate(today);
        long todayPresent = todayAttendance.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();
        long todayAbsent = todayAttendance.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                .count();

        List<StudentFeeInvoice> invoices = feeInvoiceRepository.findAll();
        BigDecimal totalBilled = BigDecimal.ZERO;
        BigDecimal totalCollected = BigDecimal.ZERO;
        BigDecimal totalPending = BigDecimal.ZERO;
        long overdueCount = 0;

        for (StudentFeeInvoice inv : invoices) {
            BigDecimal total = inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO;
            BigDecimal paid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
            totalBilled = totalBilled.add(total);
            totalCollected = totalCollected.add(paid);
            BigDecimal due = total.subtract(paid);
            if (due.compareTo(BigDecimal.ZERO) > 0 && inv.getStatus() != PaymentStatus.PAID) {
                totalPending = totalPending.add(due);
                if (inv.getDueDate() != null && inv.getDueDate().isBefore(today)) {
                    overdueCount++;
                }
            }
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("asOfDate", today.toString());
        summary.put("totalStudents", students.size());
        summary.put("activeStudents", activeStudents);
        summary.put("todayPresent", todayPresent);
        summary.put("todayAbsent", todayAbsent);
        summary.put("totalFeeBilled", totalBilled);
        summary.put("totalFeeCollected", totalCollected);
        summary.put("totalPendingFees", totalPending);
        summary.put("overdueInvoiceCount", overdueCount);
        summary.put("pendingPromotionProposals",
                proposalRepository.findByStatusIgnoreCaseOrderByCreatedAtDesc("PENDING_APPROVAL").size());
        return summary;
    }

    @Override
    @Transactional
    public PromotionProposal proposePromotion(PromotionProposalRequest req, String userEmail) {
        double threshold = req.getMinPassPercentage() != null ? req.getMinPassPercentage() : 0.0;

        List<StudentProfile> candidates = studentRepository.findAll().stream()
                .filter(s -> s.getStatus() == StudentStatus.ACTIVE)
                .filter(s -> req.getSourceClassId().equals(s.getCurrentClassId()))
                .filter(s -> req.getSourceAcademicYearId() == null
                        || req.getSourceAcademicYearId().equals(s.getAcademicYearId()))
                .filter(s -> isEligibleForPromotion(s.getId(), threshold))
                .toList();

        if (candidates.isEmpty()) {
            throw new BusinessRuleException("No eligible active students found for this promotion proposal.");
        }

        String csv = candidates.stream()
                .map(s -> String.valueOf(s.getId()))
                .collect(Collectors.joining(","));

        String title = req.getTitle() != null && !req.getTitle().isBlank()
                ? req.getTitle().trim()
                : "Promotion: Class #" + req.getSourceClassId() + " -> Class #" + req.getTargetClassId();

        return proposalRepository.save(PromotionProposal.builder()
                .title(title)
                .sourceAcademicYearId(req.getSourceAcademicYearId())
                .targetAcademicYearId(req.getTargetAcademicYearId())
                .sourceClassId(req.getSourceClassId())
                .targetClassId(req.getTargetClassId())
                .targetSectionId(req.getTargetSectionId())
                .minPassPercentage(threshold)
                .studentIdsCsv(csv)
                .studentCount(candidates.size())
                .status("PENDING_APPROVAL")
                .proposedBy(userEmail)
                .remarks(req.getRemarks())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PromotionProposal> listProposals(String status) {
        return status != null && !status.isBlank()
                ? proposalRepository.findByStatusIgnoreCaseOrderByCreatedAtDesc(status)
                : proposalRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional
    public PromotionProposal approveProposal(Long proposalId, String approverEmail, String remarks) {
        PromotionProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new ResourceNotFoundException("Promotion proposal not found: " + proposalId));
        if (!"PENDING_APPROVAL".equals(proposal.getStatus())) {
            throw new BusinessRuleException("Proposal already reviewed with status: " + proposal.getStatus());
        }

        List<Long> studentIds = Arrays.stream(proposal.getStudentIdsCsv().split(","))
                .filter(s -> !s.isBlank())
                .map(String::trim)
                .map(Long::valueOf)
                .toList();

        BulkPromotionRequest bulkReq = new BulkPromotionRequest();
        bulkReq.setStudentIds(studentIds);
        bulkReq.setTargetAcademicYearId(proposal.getTargetAcademicYearId());
        bulkReq.setTargetClassId(proposal.getTargetClassId());
        bulkReq.setTargetSectionId(proposal.getTargetSectionId());

        bulkPromotionService.promoteStudents(bulkReq);

        proposal.setStatus("APPROVED");
        proposal.setReviewedBy(approverEmail);
        proposal.setReviewedAt(Instant.now());
        if (remarks != null && !remarks.isBlank()) {
            proposal.setRemarks(remarks);
        }
        return proposalRepository.save(proposal);
    }

    @Override
    @Transactional
    public PromotionProposal rejectProposal(Long proposalId, String reviewerEmail, String remarks) {
        PromotionProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new ResourceNotFoundException("Promotion proposal not found: " + proposalId));
        if (!"PENDING_APPROVAL".equals(proposal.getStatus())) {
            throw new BusinessRuleException("Proposal already reviewed with status: " + proposal.getStatus());
        }
        proposal.setStatus("REJECTED");
        proposal.setReviewedBy(reviewerEmail);
        proposal.setReviewedAt(Instant.now());
        if (remarks != null && !remarks.isBlank()) {
            proposal.setRemarks(remarks);
        }
        return proposalRepository.save(proposal);
    }

    private boolean isEligibleForPromotion(Long studentId, double minPassPercentage) {
        if (minPassPercentage <= 0.0) {
            return true;
        }
        List<ReportCard> cards = reportCardRepository.findByStudentId(studentId);
        if (cards.isEmpty()) {
            return false;
        }
        double avg = cards.stream()
                .mapToDouble(ReportCard::getPercentage)
                .average()
                .orElse(0.0);
        return avg >= minPassPercentage;
    }

    private String buildStudentMetricsSummary(StudentProfile student) {
        List<StudentAttendance> records = attendanceRepository.findByStudentId(student.getId());
        long present = records.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();
        double attendancePct = records.isEmpty() ? 0.0 : (present * 100.0 / records.size());

        List<ReportCard> cards = reportCardRepository.findByStudentId(student.getId());
        double avgMarksPct = cards.stream()
                .mapToDouble(ReportCard::getPercentage)
                .average()
                .orElse(0.0);

        BigDecimal pendingFees = feeInvoiceRepository.findByStudentIdOrderByIdDesc(student.getId()).stream()
                .filter(i -> i.getStatus() != PaymentStatus.PAID)
                .map(i -> {
                    BigDecimal t = i.getTotalAmount() != null ? i.getTotalAmount() : BigDecimal.ZERO;
                    BigDecimal p = i.getPaidAmount() != null ? i.getPaidAmount() : BigDecimal.ZERO;
                    return t.subtract(p).max(BigDecimal.ZERO);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return String.format(
                "Student: %s | Attendance: %.1f%% (%d/%d days) | Report Cards: %d (Avg: %.1f%%) | Pending Fees: INR %s",
                student.getFullName(), attendancePct, present, records.size(),
                cards.size(), avgMarksPct, pendingFees);
    }
}