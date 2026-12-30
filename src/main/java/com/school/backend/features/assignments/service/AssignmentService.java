package com.school.backend.features.assignments.service;

import com.school.backend.features.assignments.dto.AssignmentDtos.GradeRequest;
import com.school.backend.features.assignments.dto.AssignmentDtos.Request;
import com.school.backend.features.assignments.dto.AssignmentDtos.Response;
import com.school.backend.features.assignments.dto.AssignmentDtos.SubmissionView;
import com.school.backend.features.assignments.dto.AssignmentDtos.SubmitRequest;
import java.util.List;

public interface AssignmentService {

    List<Response> list(Long classId, Long teacherId);

    Response getById(Long id);

    Response create(Request req);

    Response update(Long id, Request req);

    void delete(Long id);

    SubmissionView submit(Long assignmentId, SubmitRequest req);

    List<SubmissionView> submissions(Long assignmentId, Long studentId);

    SubmissionView grade(Long submissionId, GradeRequest req);
}