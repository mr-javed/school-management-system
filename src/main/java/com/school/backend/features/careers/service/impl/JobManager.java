package com.school.backend.features.careers.service.impl;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.careers.dto.JobDto.ApplicationStatusRequest;
import com.school.backend.features.careers.dto.JobDto.ApplicationView;
import com.school.backend.features.careers.dto.JobDto.ApplyRequest;
import com.school.backend.features.careers.dto.JobDto.Request;
import com.school.backend.features.careers.dto.JobDto.Response;
import com.school.backend.features.careers.entity.ApplicationStatus;
import com.school.backend.features.careers.entity.EmploymentType;
import com.school.backend.features.careers.entity.JobApplication;
import com.school.backend.features.careers.entity.JobOpening;
import com.school.backend.features.careers.entity.JobOpeningStatus;
import com.school.backend.features.careers.repository.JobApplicationRepository;
import com.school.backend.features.careers.repository.JobRepository;
import com.school.backend.features.careers.service.JobService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JobManager implements JobService {

    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Response> listJobs(JobOpeningStatus status) {
        List<JobOpening> items =
                status != null ? jobRepository.findByStatus(status) : jobRepository.findAll();
        return items.stream().map(Response::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Response getJob(Long id) {
        return Response.from(findJob(id));
    }

    @Override
    @Transactional
    public Response createJob(Request req) {
        JobOpening saved = jobRepository.save(JobOpening.builder()
                .title(req.getTitle().trim())
                .department(req.getDepartment())
                .location(req.getLocation())
                .employmentType(req.getEmploymentType() != null
                        ? req.getEmploymentType()
                        : EmploymentType.FULL_TIME)
                .experienceRequired(req.getExperienceRequired())
                .salaryRange(req.getSalaryRange())
                .description(req.getDescription())
                .requirements(req.getRequirements())
                .closingDate(req.getClosingDate())
                .status(req.getStatus() != null ? req.getStatus() : JobOpeningStatus.OPEN)
                .build());
        return Response.from(saved);
    }

    @Override
    @Transactional
    public Response updateJob(Long id, Request req) {
        JobOpening job = findJob(id);
        if (req.getTitle() != null && !req.getTitle().isBlank()) {
            job.setTitle(req.getTitle().trim());
        }
        if (req.getDepartment() != null) {
            job.setDepartment(req.getDepartment());
        }
        if (req.getLocation() != null) {
            job.setLocation(req.getLocation());
        }
        if (req.getEmploymentType() != null) {
            job.setEmploymentType(req.getEmploymentType());
        }
        if (req.getExperienceRequired() != null) {
            job.setExperienceRequired(req.getExperienceRequired());
        }
        if (req.getSalaryRange() != null) {
            job.setSalaryRange(req.getSalaryRange());
        }
        if (req.getDescription() != null) {
            job.setDescription(req.getDescription());
        }
        if (req.getRequirements() != null) {
            job.setRequirements(req.getRequirements());
        }
        if (req.getClosingDate() != null) {
            job.setClosingDate(req.getClosingDate());
        }
        if (req.getStatus() != null) {
            job.setStatus(req.getStatus());
        }
        return Response.from(jobRepository.save(job));
    }

    @Override
    @Transactional
    public void deleteJob(Long id) {
        jobRepository.delete(findJob(id));
    }

    @Override
    @Transactional
    public ApplicationView apply(Long jobId, ApplyRequest req) {
        JobOpening job = findJob(jobId);
        if (job.getStatus() != JobOpeningStatus.OPEN) {
            throw new BusinessRuleException("This job opening is not accepting applications");
        }
        JobApplication saved = applicationRepository.save(JobApplication.builder()
                .jobOpening(job)
                .applicantName(req.getApplicantName().trim())
                .email(req.getEmail().trim().toLowerCase())
                .phone(req.getPhone().trim())
                .qualification(req.getQualification())
                .experienceYears(req.getExperienceYears())
                .resumeUrl(req.getResumeUrl())
                .coverLetter(req.getCoverLetter())
                .status(ApplicationStatus.APPLIED)
                .build());
        return ApplicationView.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationView> listApplications(Long jobId) {
        List<JobApplication> list =
                jobId != null
                        ? applicationRepository.findByJobOpeningIdOrderByIdDesc(jobId)
                        : applicationRepository.findAll();
        return list.stream().map(ApplicationView::from).toList();
    }

    @Override
    @Transactional
    public ApplicationView updateApplicationStatus(Long applicationId, ApplicationStatusRequest req) {
        JobApplication app = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));
        app.setStatus(req.getStatus());
        if (req.getReviewNotes() != null) {
            app.setReviewNotes(req.getReviewNotes());
        }
        return ApplicationView.from(applicationRepository.save(app));
    }

    private JobOpening findJob(Long id) {
        return jobRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job opening not found: " + id));
    }
}