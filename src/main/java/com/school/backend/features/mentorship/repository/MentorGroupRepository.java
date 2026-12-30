package com.school.backend.features.mentorship.repository;

import com.school.backend.features.mentorship.entity.MentorGroup;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MentorGroupRepository extends JpaRepository<MentorGroup, Long> {
    List<MentorGroup> findByMentorId(Long mentorId);
}