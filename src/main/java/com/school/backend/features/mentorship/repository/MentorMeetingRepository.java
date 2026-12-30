package com.school.backend.features.mentorship.repository;

import com.school.backend.features.mentorship.entity.MentorMeetingLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MentorMeetingRepository extends JpaRepository<MentorMeetingLog, Long> {
    List<MentorMeetingLog> findByMentorGroupIdOrderByMeetingDateDesc(Long mentorGroupId);
}