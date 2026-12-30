package com.school.backend.features.admissions.service.impl;

import com.school.backend.common.dto.PageResponse;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.admissions.dto.AdmissionDtos.ApplicationRequest;
import com.school.backend.features.admissions.dto.AdmissionDtos.ApplicationResponse;
import com.school.backend.features.admissions.dto.AdmissionDtos.EnquiryRequest;
import com.school.backend.features.admissions.dto.AdmissionDtos.EnquiryResponse;
import com.school.backend.features.admissions.dto.AdmissionDtos.ReviewRequest;
import com.school.backend.features.admissions.entity.AdmissionApplication;
import com.school.backend.features.admissions.entity.AdmissionEnquiry;
import com.school.backend.features.admissions.entity.AdmissionStatus;
import com.school.backend.features.admissions.entity.EnquiryStatus;
import com.school.backend.features.admissions.repository.AdmissionApplicationRepository;
import com.school.backend.features.admissions.repository.AdmissionEnquiryRepository;
import com.school.backend.features.admissions.service.AdmissionService;
import com.school.backend.features.students.dto.StudentDtos;
import com.school.backend.features.students.service.StudentService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdmissionServiceImpl implements AdmissionService {

    private final AdmissionEnquiryRepository enquiryRepository;
    private final AdmissionApplicationRepository applicationRepository;
    private final StudentService studentService;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EnquiryResponse> listEnquiries(EnquiryStatus status, Pageable pageable) {
        Page<AdmissionEnquiry> page =
                (status != null)
                        ? enquiryRepository.findByStatus(status, pageable)
                        : enquiryRepository.findAll(pageable);
        return PageResponse.from(page.map(EnquiryResponse::from));
    }

    @Override
    @Transactional
    public EnquiryResponse createEnquiry(EnquiryRequest req) {
        AdmissionEnquiry enquiry = AdmissionEnquiry.builder()
                .studentName(req.getStudentName().trim())
                .parentName(req.getParentName().trim())
                .phone(req.getPhone().trim())
                .email(req.getEmail())
                .targetClassId(req.getTargetClassId())
                .targetClassName(req.getTargetClassName())
                .source(req.getSource() != null ? req.getSource() : "PORTAL")
                .notes(req.getNotes())
                .status(req.getStatus() != null ? req.getStatus() : EnquiryStatus.NEW)
                .build();
        return EnquiryResponse.from(enquiryRepository.save(enquiry));
    }

    @Override
    @Transactional
    public EnquiryResponse updateEnquiryStatus(Long id, EnquiryStatus status, String notes) {
        AdmissionEnquiry enquiry = enquiryRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enquiry not found with id " + id));
        if (status != null) {
            enquiry.setStatus(status);
        }
        if (notes != null) {
            enquiry.setNotes(notes);
        }
        return EnquiryResponse.from(enquiryRepository.save(enquiry));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ApplicationResponse> listApplications(
            AdmissionStatus status, Pageable pageable) {
        Page<AdmissionApplication> page =
                (status != null)
                        ? applicationRepository.findByStatus(status, pageable)
                        : applicationRepository.findAll(pageable);
        return PageResponse.from(page.map(ApplicationResponse::from));
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationResponse getApplication(Long id) {
        AdmissionApplication app = applicationRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + id));
        return ApplicationResponse.from(app);
    }

    @Override
    @Transactional
    public ApplicationResponse submitApplication(ApplicationRequest req) {
        String appNo = "APP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        AdmissionApplication app = AdmissionApplication.builder()
                .applicationNumber(appNo)
                .studentName(req.getStudentName().trim())
                .dateOfBirth(req.getDateOfBirth())
                .gender(req.getGender())
                .previousSchool(req.getPreviousSchool())
                .targetClassId(req.getTargetClassId())
                .targetClassName(req.getTargetClassName())
                .academicYearId(req.getAcademicYearId())
                .parentName(req.getParentName().trim())
                .phone(req.getPhone().trim())
                .email(req.getEmail())
                .address(req.getAddress())
                .remarks(req.getRemarks())
                .status(AdmissionStatus.SUBMITTED)
                .build();
        return ApplicationResponse.from(applicationRepository.save(app));
    }

    @Override
    @Transactional
    public ApplicationResponse reviewApplication(Long id, ReviewRequest req) {
        AdmissionApplication app = applicationRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + id));
        app.setStatus(req.getStatus());
        if (req.getReviewNotes() != null) {
            app.setReviewNotes(req.getReviewNotes());
        }
        AdmissionApplication saved = applicationRepository.save(app);

        if (req.getStatus() == AdmissionStatus.APPROVED) {
            StudentDtos.Request studentReq = new StudentDtos.Request();
            studentReq.setFullName(saved.getStudentName());
            studentReq.setEmail(saved.getEmail());
            studentReq.setPhone(saved.getPhone());
            studentReq.setDateOfBirth(saved.getDateOfBirth());
            studentReq.setGender(saved.getGender());
            studentReq.setAddress(saved.getAddress());
            studentReq.setCurrentClassId(saved.getTargetClassId());
            studentReq.setAcademicYearId(saved.getAcademicYearId());
            studentService.create(studentReq);
        }

        return ApplicationResponse.from(saved);
    }
}