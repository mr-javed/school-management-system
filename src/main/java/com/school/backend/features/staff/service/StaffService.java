package com.school.backend.features.staff.service;

import com.school.backend.common.dto.PageResponse;
import com.school.backend.features.staff.dto.StaffDtos.CertificationRequest;
import com.school.backend.features.staff.dto.StaffDtos.CertificationView;
import com.school.backend.features.staff.dto.StaffDtos.EducationRequest;
import com.school.backend.features.staff.dto.StaffDtos.EducationView;
import com.school.backend.features.staff.dto.StaffDtos.ExperienceRequest;
import com.school.backend.features.staff.dto.StaffDtos.ExperienceView;
import com.school.backend.features.staff.dto.StaffDtos.Request;
import com.school.backend.features.staff.dto.StaffDtos.Response;
import com.school.backend.features.staff.entity.StaffCategory;
import com.school.backend.features.staff.entity.StaffStatus;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface StaffService {

    PageResponse<Response> list(
            String search, StaffCategory category, StaffStatus status, Pageable pageable);

    Response getById(Long id);

    Response create(Request req);

    Response update(Long id, Request req);

    void delete(Long id);

    List<EducationView> educations(Long staffId);

    EducationView addEducation(Long staffId, EducationRequest req);

    List<ExperienceView> experiences(Long staffId);

    ExperienceView addExperience(Long staffId, ExperienceRequest req);

    List<CertificationView> certifications(Long staffId);

    CertificationView addCertification(Long staffId, CertificationRequest req);
}