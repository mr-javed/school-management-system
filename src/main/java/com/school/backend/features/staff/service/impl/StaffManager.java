package com.school.backend.features.staff.service.impl;

import com.school.backend.common.dto.PageResponse;
import com.school.backend.common.exception.DuplicateResourceException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.staff.dto.StaffDtos.CertificationRequest;
import com.school.backend.features.staff.dto.StaffDtos.CertificationView;
import com.school.backend.features.staff.dto.StaffDtos.EducationRequest;
import com.school.backend.features.staff.dto.StaffDtos.EducationView;
import com.school.backend.features.staff.dto.StaffDtos.ExperienceRequest;
import com.school.backend.features.staff.dto.StaffDtos.ExperienceView;
import com.school.backend.features.staff.dto.StaffDtos.Request;
import com.school.backend.features.staff.dto.StaffDtos.Response;
import com.school.backend.features.staff.entity.StaffCategory;
import com.school.backend.features.staff.entity.StaffCertification;
import com.school.backend.features.staff.entity.StaffEducation;
import com.school.backend.features.staff.entity.StaffExperience;
import com.school.backend.features.staff.entity.StaffProfile;
import com.school.backend.features.staff.entity.StaffStatus;
import com.school.backend.features.staff.repository.StaffRepository;
import com.school.backend.features.staff.service.StaffService;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StaffManager implements StaffService {

    private final StaffRepository staffRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<Response> list(
            String search, StaffCategory category, StaffStatus status, Pageable pageable) {
        Page<StaffProfile> page;
        if (search != null && !search.isBlank()) {
            page = staffRepository
                    .findByFullNameContainingIgnoreCaseOrEmployeeCodeContainingIgnoreCase(
                            search.trim(), search.trim(), pageable);
        } else if (category != null && status != null) {
            page = staffRepository.findByCategoryAndStatus(category, status, pageable);
        } else if (category != null) {
            page = staffRepository.findByCategory(category, pageable);
        } else if (status != null) {
            page = staffRepository.findByStatus(status, pageable);
        } else {
            page = staffRepository.findAll(pageable);
        }
        return PageResponse.from(page.map(Response::from));
    }

    @Override
    @Transactional(readOnly = true)
    public Response getById(Long id) {
        return Response.from(findStaff(id));
    }

    @Override
    @Transactional
    public Response create(Request req) {
        String code =
                (req.getEmployeeCode() != null && !req.getEmployeeCode().isBlank())
                        ? req.getEmployeeCode().trim().toUpperCase()
                        : "EMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String email = req.getEmail().trim().toLowerCase();

        if (staffRepository.existsByEmployeeCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Employee code already exists: " + code);
        }
        if (staffRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Staff email already exists: " + email);
        }

        StaffProfile saved = staffRepository.save(StaffProfile.builder()
                .employeeCode(code)
                .fullName(req.getFullName().trim())
                .email(email)
                .phone(req.getPhone())
                .dateOfBirth(req.getDateOfBirth())
                .gender(req.getGender())
                .category(req.getCategory() != null ? req.getCategory() : StaffCategory.TEACHING)
                .designation(req.getDesignation())
                .departmentId(req.getDepartmentId())
                .userId(req.getUserId())
                .joiningDate(req.getJoiningDate())
                .qualification(req.getQualification())
                .experienceYears(req.getExperienceYears())
                .address(req.getAddress())
                .city(req.getCity())
                .state(req.getState())
                .photoUrl(req.getPhotoUrl())
                .bio(req.getBio())
                .status(req.getStatus() != null ? req.getStatus() : StaffStatus.ACTIVE)
                .featuredOnPublicSite(req.getFeaturedOnPublicSite() == null || req.getFeaturedOnPublicSite())
                .build());
        return Response.from(saved);
    }

    @Override
    @Transactional
    public Response update(Long id, Request req) {
        StaffProfile s = findStaff(id);
        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            s.setFullName(req.getFullName().trim());
        }
        if (req.getEmail() != null && !req.getEmail().isBlank()) {
            String nextEmail = req.getEmail().trim().toLowerCase();
            if (!nextEmail.equalsIgnoreCase(s.getEmail())
                    && staffRepository.existsByEmailIgnoreCase(nextEmail)) {
                throw new DuplicateResourceException("Staff email already exists: " + nextEmail);
            }
            s.setEmail(nextEmail);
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
        if (req.getCategory() != null) {
            s.setCategory(req.getCategory());
        }
        if (req.getDesignation() != null) {
            s.setDesignation(req.getDesignation());
        }
        if (req.getDepartmentId() != null) {
            s.setDepartmentId(req.getDepartmentId());
        }
        if (req.getUserId() != null) {
            s.setUserId(req.getUserId());
        }
        if (req.getJoiningDate() != null) {
            s.setJoiningDate(req.getJoiningDate());
        }
        if (req.getQualification() != null) {
            s.setQualification(req.getQualification());
        }
        if (req.getExperienceYears() != null) {
            s.setExperienceYears(req.getExperienceYears());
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
        if (req.getPhotoUrl() != null) {
            s.setPhotoUrl(req.getPhotoUrl());
        }
        if (req.getBio() != null) {
            s.setBio(req.getBio());
        }
        if (req.getStatus() != null) {
            s.setStatus(req.getStatus());
        }
        if (req.getFeaturedOnPublicSite() != null) {
            s.setFeaturedOnPublicSite(req.getFeaturedOnPublicSite());
        }
        return Response.from(staffRepository.save(s));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        staffRepository.delete(findStaff(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EducationView> educations(Long staffId) {
        findStaff(staffId);
        return entityManager
                .createQuery(
                        "SELECT e FROM StaffEducation e WHERE e.staff.id = :sid ORDER BY e.id DESC",
                        StaffEducation.class)
                .setParameter("sid", staffId)
                .getResultList()
                .stream()
                .map(EducationView::from)
                .toList();
    }

    @Override
    @Transactional
    public EducationView addEducation(Long staffId, EducationRequest req) {
        StaffProfile staff = findStaff(staffId);
        StaffEducation edu = StaffEducation.builder()
                .staff(staff)
                .degree(req.getDegree().trim())
                .institution(req.getInstitution().trim())
                .specialization(req.getSpecialization())
                .completionYear(req.getCompletionYear())
                .gradeOrScore(req.getGradeOrScore())
                .build();
        entityManager.persist(edu);
        return EducationView.from(edu);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExperienceView> experiences(Long staffId) {
        findStaff(staffId);
        return entityManager
                .createQuery(
                        "SELECT e FROM StaffExperience e WHERE e.staff.id = :sid ORDER BY e.id DESC",
                        StaffExperience.class)
                .setParameter("sid", staffId)
                .getResultList()
                .stream()
                .map(ExperienceView::from)
                .toList();
    }

    @Override
    @Transactional
    public ExperienceView addExperience(Long staffId, ExperienceRequest req) {
        StaffProfile staff = findStaff(staffId);
        StaffExperience exp = StaffExperience.builder()
                .staff(staff)
                .organization(req.getOrganization().trim())
                .roleTitle(req.getRoleTitle().trim())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .summary(req.getSummary())
                .build();
        entityManager.persist(exp);
        return ExperienceView.from(exp);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificationView> certifications(Long staffId) {
        findStaff(staffId);
        return entityManager
                .createQuery(
                        "SELECT c FROM StaffCertification c WHERE c.staff.id = :sid ORDER BY c.id DESC",
                        StaffCertification.class)
                .setParameter("sid", staffId)
                .getResultList()
                .stream()
                .map(CertificationView::from)
                .toList();
    }

    @Override
    @Transactional
    public CertificationView addCertification(Long staffId, CertificationRequest req) {
        StaffProfile staff = findStaff(staffId);
        StaffCertification cert = StaffCertification.builder()
                .staff(staff)
                .title(req.getTitle().trim())
                .issuer(req.getIssuer().trim())
                .issueDate(req.getIssueDate())
                .expiryDate(req.getExpiryDate())
                .credentialUrl(req.getCredentialUrl())
                .build();
        entityManager.persist(cert);
        return CertificationView.from(cert);
    }

    private StaffProfile findStaff(Long id) {
        return staffRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id " + id));
    }
}