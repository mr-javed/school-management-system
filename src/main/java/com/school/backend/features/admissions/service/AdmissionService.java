package com.school.backend.features.admissions.service;

import com.school.backend.common.dto.PageResponse;
import com.school.backend.features.admissions.dto.AdmissionDtos.ApplicationRequest;
import com.school.backend.features.admissions.dto.AdmissionDtos.ApplicationResponse;
import com.school.backend.features.admissions.dto.AdmissionDtos.EnquiryRequest;
import com.school.backend.features.admissions.dto.AdmissionDtos.EnquiryResponse;
import com.school.backend.features.admissions.dto.AdmissionDtos.ReviewRequest;
import com.school.backend.features.admissions.entity.AdmissionStatus;
import com.school.backend.features.admissions.entity.EnquiryStatus;
import org.springframework.data.domain.Pageable;

public interface AdmissionService {

    PageResponse<EnquiryResponse> listEnquiries(EnquiryStatus status, Pageable pageable);

    EnquiryResponse createEnquiry(EnquiryRequest req);

    EnquiryResponse updateEnquiryStatus(Long id, EnquiryStatus status, String notes);

    PageResponse<ApplicationResponse> listApplications(AdmissionStatus status, Pageable pageable);

    ApplicationResponse getApplication(Long id);

    ApplicationResponse submitApplication(ApplicationRequest req);

    ApplicationResponse reviewApplication(Long id, ReviewRequest req);
}