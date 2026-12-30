package com.school.backend.features.students.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.common.export.ExcelExportService;
import com.school.backend.features.students.dto.StudentBulkPromotionDtos.BulkPromotionRequest;
import com.school.backend.features.students.dto.StudentBulkPromotionDtos.SectionTransferRequest;
import com.school.backend.features.students.entity.StudentEnrollment;
import com.school.backend.features.students.entity.StudentProfile;
import com.school.backend.features.students.entity.StudentStatus;
import com.school.backend.features.students.repository.StudentEnrollmentRepository;
import com.school.backend.features.students.repository.StudentRepository;
import com.school.backend.features.students.service.StudentBulkAndPromotionService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class StudentBulkAndPromotionServiceImpl implements StudentBulkAndPromotionService {

    private final StudentRepository studentRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final ExcelExportService excelExportService;

    @Override
    @Transactional(readOnly = true)
    public byte[] exportStudentsExcel(Long classId) {
        List<StudentProfile> students = studentRepository.findAll().stream()
                .filter(s -> classId == null || classId.equals(s.getCurrentClassId()))
                .toList();

        List<String> headers = List.of(
                "Admission No", "Full Name", "Email", "Phone", "Gender",
                "DOB", "Class ID", "Section ID", "Status");

        List<List<String>> rows = students.stream()
                .map(s -> List.of(
                        str(s.getAdmissionNumber()),
                        str(s.getFullName()),
                        str(s.getEmail()),
                        str(s.getPhone()),
                        str(s.getGender()),
                        s.getDateOfBirth() != null ? s.getDateOfBirth().toString() : "",
                        s.getCurrentClassId() != null ? s.getCurrentClassId().toString() : "",
                        s.getCurrentSectionId() != null ? s.getCurrentSectionId().toString() : "",
                        s.getStatus().name()))
                .toList();

        return excelExportService.exportToXlsx("Students", headers, rows);
    }

    @Override
    @Transactional
    public Map<String, Object> importStudentsCsv(MultipartFile file) {
        int imported = 0;
        List<String> errors = new ArrayList<>();
        long seq = studentRepository.count() + 1;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            int rowNum = 0;
            while ((line = reader.readLine()) != null) {
                rowNum++;
                if (rowNum == 1 && line.toLowerCase().contains("fullname")) {
                    continue; // skip header
                }
                if (line.isBlank()) {
                    continue;
                }
                String[] cols = line.split(",", -1);
                if (cols.length < 2) {
                    errors.add("Row " + rowNum + ": insufficient columns");
                    continue;
                }
                String fullName = cols[0].trim();
                String email = cols.length > 1 && !cols[1].isBlank() ? cols[1].trim() : null;
                String phone = cols.length > 2 ? cols[2].trim() : null;
                String gender = cols.length > 3 ? cols[3].trim() : null;
                Long classId = cols.length > 4 && !cols[4].isBlank() ? Long.valueOf(cols[4].trim()) : null;
                Long sectionId = cols.length > 5 && !cols[5].isBlank() ? Long.valueOf(cols[5].trim()) : null;

                String admNo = String.format("ADM-%d-%05d", LocalDate.now().getYear(), seq++);
                studentRepository.save(StudentProfile.builder()
                        .admissionNumber(admNo)
                        .fullName(fullName)
                        .email(email)
                        .phone(phone)
                        .gender(gender)
                        .currentClassId(classId)
                        .currentSectionId(sectionId)
                        .status(StudentStatus.ACTIVE)
                        .build());
                imported++;
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to import CSV: " + e.getMessage(), e);
        }
        return Map.of("importedCount", imported, "errors", errors);
    }

    @Override
    @Transactional
    public Map<String, Object> promoteStudents(BulkPromotionRequest req) {
        int promoted = 0;
        for (Long studentId : req.getStudentIds()) {
            StudentProfile student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

            enrollmentRepository.findByStudentIdOrderByEnrolledDateDesc(studentId).forEach(e -> {
                if (e.isCurrentEnrollment()) {
                    e.setCurrentEnrollment(false);
                    enrollmentRepository.save(e);
                }
            });

            student.setAcademicYearId(req.getTargetAcademicYearId());
            student.setCurrentClassId(req.getTargetClassId());
            student.setCurrentSectionId(req.getTargetSectionId());
            studentRepository.save(student);

            enrollmentRepository.save(StudentEnrollment.builder()
                    .student(student)
                    .academicYearId(req.getTargetAcademicYearId())
                    .classId(req.getTargetClassId())
                    .sectionId(req.getTargetSectionId())
                    .enrolledDate(LocalDate.now())
                    .currentEnrollment(true)
                    .build());
            promoted++;
        }
        return Map.of("promotedCount", promoted, "targetClassId", req.getTargetClassId());
    }

    @Override
    @Transactional
    public StudentProfile transferSection(Long studentId, SectionTransferRequest req) {
        StudentProfile student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        student.setCurrentSectionId(req.getTargetSectionId());
        studentRepository.save(student);

        enrollmentRepository.findByStudentIdOrderByEnrolledDateDesc(studentId).stream()
                .filter(StudentEnrollment::isCurrentEnrollment)
                .findFirst()
                .ifPresent(e -> {
                    e.setSectionId(req.getTargetSectionId());
                    if (req.getNewRollNumber() != null) {
                        e.setRollNumber(req.getNewRollNumber());
                    }
                    enrollmentRepository.save(e);
                });
        return student;
    }

    private String str(String v) {
        return v != null ? v : "";
    }
}