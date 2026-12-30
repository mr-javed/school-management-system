package com.school.backend.features.mentorship.repository;

import com.school.backend.features.mentorship.entity.MenteeAllocation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenteeAllocationRepository extends JpaRepository<MenteeAllocation, Long> {
    List<MenteeAllocation> findByMentorGroupId(Long mentorGroupId);

    List<MenteeAllocation> findByStudentId(Long studentId);
}