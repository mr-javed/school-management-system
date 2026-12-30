package com.school.backend.features.careers.repository;

import com.school.backend.features.careers.entity.JobOpening;
import com.school.backend.features.careers.entity.JobOpeningStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<JobOpening, Long> {
    List<JobOpening> findByStatus(JobOpeningStatus status);
}