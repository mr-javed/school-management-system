package com.school.backend.features.students.service.impl;

import com.school.backend.common.dto.PageResponse;
import com.school.backend.common.exception.DuplicateResourceException;
import com.school.backend.common.exception.ResourceNotFoundException;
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
import com.school.backend.features.students.entity.ParentGuardian;
import com.school.backend.features.students.entity.StudentDisciplineLog;
import com.school.backend.features.students.entity.StudentDocument;
import com.school.backend.features.students.entity.StudentEnrollment;
import com.school.backend.features.students.entity.StudentProfile;
import com.school.backend.features.students.entity.StudentStatus;
import com.school.backend.features.students.entity.TransferCertificate;
import com.school.backend.features.students.repository.ParentGuardianRepository;
import com.school.backend.features.students.repository.StudentDisciplineRepository;
import com.school.backend.features.students.repository.StudentEnrollmentRepository;
import com.school.backend.features.students.repository.StudentRepository;
import com.school.backend.features.students.service.StudentService;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final ParentGuardianRepository guardianRepository;
    private final StudentDisciplineRepository disciplineRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<Response> list(
            String search, Long classId, StudentStatus status, Pageable pageable) {
        Page<StudentProfile> page;
        if (search != null && !search.isBlank()) {
            page = studentRepository
                    .findByFullNameContainingIgnoreCaseOrAdmissionNumberContainingIgnoreCase(
                            search.trim(), search.trim(), pageable);
        } else if (classId != null) {
            page = studentRepository.findByCurrentClassId(classId, pageable);
        } else if (status != null) {
            page = studentRepository.findByStatus(status, pageable);
        } else {
            page = studentRepository.findAll(pageable);
        }
        return PageResponse.from(page.map(Response::from));
    }

    @Override
    @Transactional(readOnly = true)
    public Response getById(Long id) {
        return Response.from(findStudent(id));
    }

    @Override
    @Transactional
    public Response create(Request req) {
        String admNo =
                (req.getAdmissionNumber() != null && !req.getAdmissionNumber().isBlank())
                        ? req.getAdmissionNumber().trim().toUpperCase()
                        : "ADM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        if (studentRepository.existsByAdmissionNumberIgnoreCase(admNo)) {
            throw new DuplicateResourceException("Admission number already exists: " + admNo);
        }

        StudentProfile student = StudentProfile.builder()
                .admissionNumber(admNo)
                .fullName(req.getFullName().trim())
                .email(req.getEmail())
                .phone(req.getPhone())
                .dateOfBirth(req.getDateOfBirth())
                .gender(req.getGender())
                .bloodGroup(req.getBloodGroup())
                .nationality(req.getNationality() != null ? req.getNationality() : "Indian")
                .category(req.getCategory())
                .address(req.getAddress())
                .city(req.getCity())
                .state(req.getState())
                .postalCode(req.getPostalCode())
                .photoUrl(req.getPhotoUrl())
                .userId(req.getUserId())
                .currentClassId(req.getCurrentClassId())
                .currentSectionId(req.getCurrentSectionId())
                .academicYearId(req.getAcademicYearId())
                .status(req.getStatus() != null ? req.getStatus() : StudentStatus.ACTIVE)
                .medicalNotes(req.getMedicalNotes())
                .coCurricularActivities(req.getCoCurricularActivities())
                .build();

        StudentProfile saved = studentRepository.save(student);

        if (saved.getCurrentClassId() != null && saved.getAcademicYearId() != null) {
            enrollmentRepository.save(StudentEnrollment.builder()
                    .student(saved)
                    .academicYearId(saved.getAcademicYearId())
                    .classId(saved.getCurrentClassId())
                    .sectionId(saved.getCurrentSectionId())
                    .enrolledDate(LocalDate.now())
                    .currentEnrollment(true)
                    .build());
        }

        return Response.from(saved);
    }

    @Override
    @Transactional
    public Response update(Long id, Request req) {
        StudentProfile s = findStudent(id);
        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            s.setFullName(req.getFullName().trim());
        }
        if (req.getEmail() != null) {
            s.setEmail(req.getEmail());
        }
        if (req.getPhone() != null) {
            s.setPhone(req.getPhone());
        }
        if (req.getDateOfBirth() != null) {
            s.setDateOfBirth(req.getDateOfBirth());
        }
        if (req.getGender() != null) {
            s.setGender(req.getGender());
        }
        if (req.getBloodGroup() != null) {
            s.setBloodGroup(req.getBloodGroup());
        }
        if (req.getNationality() != null) {
            s.setNationality(req.getNationality());
        }
        if (req.getCategory() != null) {
            s.setCategory(req.getCategory());
        }
        if (req.getAddress() != null) {
            s.setAddress(req.getAddress());
        }
        if (req.getCity() != null) {
            s.setCity(req.getCity());
        }
        if (req.getState() != null) {
            s.setState(req.getState());
        }
        if (req.getPostalCode() != null) {
            s.setPostalCode(req.getPostalCode());
        }
        if (req.getPhotoUrl() != null) {
            s.setPhotoUrl(req.getPhotoUrl());
        }
        if (req.getUserId() != null) {
            s.setUserId(req.getUserId());
        }
        if (req.getCurrentClassId() != null) {
            s.setCurrentClassId(req.getCurrentClassId());
        }
        if (req.getCurrentSectionId() != null) {
            s.setCurrentSectionId(req.getCurrentSectionId());
        }
        if (req.getAcademicYearId() != null) {
            s.setAcademicYearId(req.getAcademicYearId());
        }
        if (req.getStatus() != null) {
            s.setStatus(req.getStatus());
        }
        if (req.getMedicalNotes() != null) {
            s.setMedicalNotes(req.getMedicalNotes());
        }
        if (req.getCoCurricularActivities() != null) {
            s.setCoCurricularActivities(req.getCoCurricularActivities());
        }
        return Response.from(studentRepository.save(s));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        studentRepository.delete(findStudent(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentView> enrollments(Long studentId) {
        findStudent(studentId);
        return enrollmentRepository.findByStudentIdOrderByIdDesc(studentId).stream()
                .map(EnrollmentView::from)
                .toList();
    }

    @Override
    @Transactional
    public EnrollmentView enroll(Long studentId, EnrollmentRequest req) {
        StudentProfile student = findStudent(studentId);
        enrollmentRepository
                .findByStudentIdOrderByIdDesc(studentId)
                .forEach(e -> {
                    e.setCurrentEnrollment(false);
                    enrollmentRepository.save(e);
                });

        StudentEnrollment enrollment = enrollmentRepository.save(StudentEnrollment.builder()
                .student(student)
                .academicYearId(req.getAcademicYearId())
                .classId(req.getClassId())
                .sectionId(req.getSectionId())
                .rollNumber(req.getRollNumber())
                .enrolledDate(LocalDate.now())
                .currentEnrollment(true)
                .build());

        student.setAcademicYearId(req.getAcademicYearId());
        student.setCurrentClassId(req.getClassId());
        student.setCurrentSectionId(req.getSectionId());
        studentRepository.save(student);

        return EnrollmentView.from(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuardianView> guardians(Long studentId) {
        findStudent(studentId);
        return guardianRepository.findByStudentId(studentId).stream()
                .map(GuardianView::from)
                .toList();
    }

    @Override
    @Transactional
    public GuardianView addGuardian(Long studentId, GuardianRequest req) {
        StudentProfile student = findStudent(studentId);
        ParentGuardian guardian = guardianRepository.save(ParentGuardian.builder()
                .userId(req.getUserId())
                .student(student)
                .fullName(req.getFullName().trim())
                .relation(req.getRelation().trim())
                .phone(req.getPhone().trim())
                .email(req.getEmail())
                .occupation(req.getOccupation())
                .address(req.getAddress())
                .primaryContact(Boolean.TRUE.equals(req.getPrimaryContact()))
                .build());
        return GuardianView.from(guardian);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisciplineView> disciplineLogs(Long studentId) {
        List<StudentDisciplineLog> logs =
                (studentId != null)
                        ? disciplineRepository.findByStudentIdOrderByIncidentDateDesc(studentId)
                        : disciplineRepository.findAllByOrderByIncidentDateDesc();
        return logs.stream().map(DisciplineView::from).toList();
    }

    @Override
    @Transactional
    public DisciplineView addDisciplineLog(Long studentId, DisciplineRequest req) {
        StudentProfile student = findStudent(studentId);
        StudentDisciplineLog log = disciplineRepository.save(StudentDisciplineLog.builder()
                .student(student)
                .incidentDate(req.getIncidentDate() != null ? req.getIncidentDate() : LocalDate.now())
                .incidentType(req.getIncidentType().trim())
                .severity(req.getSeverity() != null ? req.getSeverity() : "LOW")
                .description(req.getDescription().trim())
                .actionTaken(req.getActionTaken())
                .reportedBy(req.getReportedBy())
                .resolved(Boolean.TRUE.equals(req.getResolved()))
                .build());
        return DisciplineView.from(log);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentView> documents(Long studentId) {
        findStudent(studentId);
        return entityManager
                .createQuery(
                        "SELECT d FROM StudentDocument d WHERE d.student.id = :sid ORDER BY d.id DESC",
                        StudentDocument.class)
                .setParameter("sid", studentId)
                .getResultList()
                .stream()
                .map(DocumentView::from)
                .toList();
    }

    @Override
    @Transactional
    public DocumentView addDocument(Long studentId, DocumentRequest req) {
        StudentProfile student = findStudent(studentId);
        StudentDocument doc = StudentDocument.builder()
                .student(student)
                .documentType(req.getDocumentType().trim())
                .title(req.getTitle().trim())
                .fileUrl(req.getFileUrl().trim())
                .verified(Boolean.TRUE.equals(req.getVerified()))
                .build();
        entityManager.persist(doc);
        return DocumentView.from(doc);
    }

    @Override
    @Transactional
    public TcView issueTransferCertificate(Long studentId, TcRequest req) {
        StudentProfile student = findStudent(studentId);
        String tcNo =
                (req.getTcNumber() != null && !req.getTcNumber().isBlank())
                        ? req.getTcNumber().trim().toUpperCase()
                        : "TC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        TransferCertificate tc = TransferCertificate.builder()
                .student(student)
                .tcNumber(tcNo)
                .issueDate(req.getIssueDate() != null ? req.getIssueDate() : LocalDate.now())
                .reason(req.getReason().trim())
                .conduct(req.getConduct() != null ? req.getConduct() : "GOOD")
                .remarks(req.getRemarks())
                .issued(true)
                .build();
        entityManager.persist(tc);

        student.setStatus(StudentStatus.TRANSFERRED);
        studentRepository.save(student);

        return TcView.from(tc);
    }

    private StudentProfile findStudent(Long id) {
        return studentRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + id));
    }
}