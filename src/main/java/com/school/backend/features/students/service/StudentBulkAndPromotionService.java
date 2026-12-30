package com.school.backend.features.students.service;

import com.school.backend.features.students.dto.StudentBulkPromotionDtos.BulkPromotionRequest;
import com.school.backend.features.students.dto.StudentBulkPromotionDtos.SectionTransferRequest;
import com.school.backend.features.students.entity.StudentProfile;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

public interface StudentBulkAndPromotionService {

    byte[] exportStudentsExcel(Long classId);

    Map<String, Object> importStudentsCsv(MultipartFile file);

    Map<String, Object> promoteStudents(BulkPromotionRequest req);

    StudentProfile transferSection(Long studentId, SectionTransferRequest req);
}