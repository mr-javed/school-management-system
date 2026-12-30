package com.school.backend.features.students.service;

import com.school.backend.common.dto.PageResponse;
import com.school.backend.features.students.dto.StudentDtos.DisciplineRequest;
import com.school.backend.features.students.dto.StudentDtos.DisciplineView;
import com.school.backend.features.students.dto.StudentDtos.DocumentRequest;
import com.school.backend.features.students.dto.StudentDtos.DocumentView;
import com.school.backend.features.students.dto.StudentDtos.EnrollmentRequest;
import com.school.backend.features.students.dto.StudentDtos.EnrollmentView;
import com.school.backend.features.students.dto.StudentDtos.GuardianRequest;
import com.school.backend.features.students.dto.StudentDtos.GuardianView;
import com.school.backend.features.students.dto.StudentDtos.Request;
import com.school.backend.features.students.dto.StudentDtos.Response;
import com.school.backend.features.students.dto.StudentDtos.TcRequest;
import com.school.backend.features.students.dto.StudentDtos.TcView;
import com.school.backend.features.students.entity.StudentStatus;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface StudentService {

    PageResponse<Response> list(String search, Long classId, StudentStatus status, Pageable pageable);

    Response getById(Long id);

    Response create(Request req);

    Response update(Long id, Request req);

    void delete(Long id);

    List<EnrollmentView> enrollments(Long studentId);

    EnrollmentView enroll(Long studentId, EnrollmentRequest req);

    List<GuardianView> guardians(Long studentId);

    GuardianView addGuardian(Long studentId, GuardianRequest req);

    List<DisciplineView> disciplineLogs(Long studentId);

    DisciplineView addDisciplineLog(Long studentId, DisciplineRequest req);

    List<DocumentView> documents(Long studentId);

    DocumentView addDocument(Long studentId, DocumentRequest req);

    TcView issueTransferCertificate(Long studentId, TcRequest req);
}