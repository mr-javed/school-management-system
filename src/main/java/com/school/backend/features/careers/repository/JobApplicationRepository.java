package com.school.backend.features.careers.repository;

import com.school.backend.features.careers.entity.JobApplication;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByJobOpeningIdOrderByIdDesc(Long jobOpeningId);
}