package com.school.backend.features.mentorship.service;

import com.school.backend.features.mentorship.dto.MentorshipDtos.AllocateRequest;
import com.school.backend.features.mentorship.dto.MentorshipDtos.GroupRequest;
import com.school.backend.features.mentorship.dto.MentorshipDtos.MeetingLogRequest;
import com.school.backend.features.mentorship.dto.MentorshipDtos.RemarkRequest;
import com.school.backend.features.mentorship.entity.MenteeAllocation;
import com.school.backend.features.mentorship.entity.MentorGroup;
import com.school.backend.features.mentorship.entity.MentorMeetingLog;
import com.school.backend.features.mentorship.entity.MentorRemark;
import java.util.List;

public interface MentorshipService {

    List<MentorGroup> listGroups(Long mentorId);

    MentorGroup createGroup(GroupRequest req);

    List<MenteeAllocation> listAllocations(Long groupId, Long studentId);

    MenteeAllocation allocateMentee(AllocateRequest req);

    List<MentorMeetingLog> listMeetings(Long groupId);

    MentorMeetingLog logMeeting(MeetingLogRequest req);

    List<MentorRemark> listRemarks(Long studentId);

    MentorRemark addRemark(RemarkRequest req);
}