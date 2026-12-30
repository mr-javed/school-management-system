package com.school.backend.features.assignments.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.assignments.dto.AssignmentDtos.GradeRequest;
import com.school.backend.features.assignments.dto.AssignmentDtos.Request;
import com.school.backend.features.assignments.dto.AssignmentDtos.Response;
import com.school.backend.features.assignments.dto.AssignmentDtos.SubmissionView;
import com.school.backend.features.assignments.dto.AssignmentDtos.SubmitRequest;
import com.school.backend.features.assignments.entity.Assignment;
import com.school.backend.features.assignments.entity.AssignmentSubmission;
import com.school.backend.features.assignments.entity.SubmissionStatus;
import com.school.backend.features.assignments.repository.AssignmentRepository;
import com.school.backend.features.assignments.repository.AssignmentSubmissionRepository;
import com.school.backend.features.assignments.service.AssignmentService;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Response> list(Long classId, Long teacherId) {
        List<Assignment> items =
                classId != null
                        ? assignmentRepository.findByClassId(classId)
                        : teacherId != null
                                ? assignmentRepository.findByTeacherId(teacherId)
                                : assignmentRepository.findAll();
        return items.stream().map(Response::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Response getById(Long id) {
        return Response.from(findAssignment(id));
    }

    @Override
    @Transactional
    public Response create(Request req) {
        Assignment saved = assignmentRepository.save(Assignment.builder()
                .title(req.getTitle().trim())
                .description(req.getDescription())
                .classId(req.getClassId())
                .sectionId(req.getSectionId())
                .subjectId(req.getSubjectId())
                .teacherId(req.getTeacherId())
                .dueDate(req.getDueDate())
                .maxMarks(req.getMaxMarks() != null ? req.getMaxMarks() : 20)
                .attachmentUrl(req.getAttachmentUrl())
                .active(req.getActive() == null || req.getActive())
                .build());
        return Response.from(saved);
    }

    @Override
    @Transactional
    public Response update(Long id, Request req) {
        Assignment a = findAssignment(id);
        if (req.getTitle() != null && !req.getTitle().isBlank()) {
            a.setTitle(req.getTitle().trim());
        }
        if (req.getDescription() != null) {
            a.setDescription(req.getDescription());
        }
        if (req.getClassId() != null) {
            a.setClassId(req.getClassId());
        }
        if (req.getSectionId() != null) {
            a.setSectionId(req.getSectionId());
        }
        if (req.getSubjectId() != null) {
            a.setSubjectId(req.getSubjectId());
        }
        if (req.getTeacherId() != null) {
            a.setTeacherId(req.getTeacherId());
        }
        if (req.getDueDate() != null) {
            a.setDueDate(req.getDueDate());
        }
        if (req.getMaxMarks() != null) {
            a.setMaxMarks(req.getMaxMarks());
        }
        if (req.getAttachmentUrl() != null) {
            a.setAttachmentUrl(req.getAttachmentUrl());
        }
        if (req.getActive() != null) {
            a.setActive(req.getActive());
        }
        return Response.from(assignmentRepository.save(a));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        assignmentRepository.delete(findAssignment(id));
    }

    @Override
    @Transactional
    public SubmissionView submit(Long assignmentId, SubmitRequest req) {
        Assignment assignment = findAssignment(assignmentId);
        AssignmentSubmission sub = submissionRepository
                .findByAssignmentIdAndStudentId(assignmentId, req.getStudentId())
                .orElseGet(() -> AssignmentSubmission.builder()
                        .assignment(assignment)
                        .studentId(req.getStudentId())
                        .build());

        sub.setStudentName(req.getStudentName());
        sub.setContent(req.getContent());
        sub.setSubmissionUrl(req.getSubmissionUrl());
        sub.setSubmittedAt(Instant.now());
        boolean late =
                assignment.getDueDate() != null && LocalDate.now().isAfter(assignment.getDueDate());
        sub.setStatus(late ? SubmissionStatus.LATE : SubmissionStatus.SUBMITTED);
        return SubmissionView.from(submissionRepository.save(sub));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionView> submissions(Long assignmentId, Long studentId) {
        List<AssignmentSubmission> list =
                assignmentId != null
                        ? submissionRepository.findByAssignmentId(assignmentId)
                        : studentId != null
                                ? submissionRepository.findByStudentId(studentId)
                                : submissionRepository.findAll();
        return list.stream().map(SubmissionView::from).toList();
    }

    @Override
    @Transactional
    public SubmissionView grade(Long submissionId, GradeRequest req) {
        AssignmentSubmission sub = submissionRepository
                .findById(submissionId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Submission not found: " + submissionId));
        sub.setMarksObtained(req.getMarksObtained());
        sub.setFeedback(req.getFeedback());
        sub.setStatus(req.getStatus() != null ? req.getStatus() : SubmissionStatus.GRADED);
        return SubmissionView.from(submissionRepository.save(sub));
    }

    private Assignment findAssignment(Long id) {
        return assignmentRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + id));
    }
}