package com.school.backend.features.careers.service;

import com.school.backend.features.careers.dto.JobDto.ApplicationStatusRequest;
import com.school.backend.features.careers.dto.JobDto.ApplicationView;
import com.school.backend.features.careers.dto.JobDto.ApplyRequest;
import com.school.backend.features.careers.dto.JobDto.Request;
import com.school.backend.features.careers.dto.JobDto.Response;
import com.school.backend.features.careers.entity.JobOpeningStatus;
import java.util.List;

public interface JobService {

    List<Response> listJobs(JobOpeningStatus status);

    Response getJob(Long id);

    Response createJob(Request req);

    Response updateJob(Long id, Request req);

    void deleteJob(Long id);

    ApplicationView apply(Long jobId, ApplyRequest req);

    List<ApplicationView> listApplications(Long jobId);

    ApplicationView updateApplicationStatus(Long applicationId, ApplicationStatusRequest req);
}