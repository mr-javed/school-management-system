package com.school.backend.features.mentorship.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.mentorship.dto.MentorshipDtos.AllocateRequest;
import com.school.backend.features.mentorship.dto.MentorshipDtos.GroupRequest;
import com.school.backend.features.mentorship.dto.MentorshipDtos.MeetingLogRequest;
import com.school.backend.features.mentorship.dto.MentorshipDtos.RemarkRequest;
import com.school.backend.features.mentorship.entity.MenteeAllocation;
import com.school.backend.features.mentorship.entity.MentorGroup;
import com.school.backend.features.mentorship.entity.MentorMeetingLog;
import com.school.backend.features.mentorship.entity.MentorRemark;
import com.school.backend.features.mentorship.repository.MenteeAllocationRepository;
import com.school.backend.features.mentorship.repository.MentorGroupRepository;
import com.school.backend.features.mentorship.repository.MentorMeetingRepository;
import com.school.backend.features.mentorship.service.MentorshipService;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MentorshipServiceImpl implements MentorshipService {

    private final MentorGroupRepository groupRepository;
    private final MenteeAllocationRepository allocationRepository;
    private final MentorMeetingRepository meetingRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public List<MentorGroup> listGroups(Long mentorId) {
        return mentorId != null
                ? groupRepository.findByMentorId(mentorId)
                : groupRepository.findAll();
    }

    @Override
    @Transactional
    public MentorGroup createGroup(GroupRequest req) {
        return groupRepository.save(MentorGroup.builder()
                .name(req.getName().trim())
                .mentorId(req.getMentorId())
                .mentorName(req.getMentorName())
                .academicYearId(req.getAcademicYearId())
                .description(req.getDescription())
                .active(req.getActive() == null || req.getActive())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenteeAllocation> listAllocations(Long groupId, Long studentId) {
        if (groupId != null) {
            return allocationRepository.findByMentorGroupId(groupId);
        }
        if (studentId != null) {
            return allocationRepository.findByStudentId(studentId);
        }
        return allocationRepository.findAll();
    }

    @Override
    @Transactional
    public MenteeAllocation allocateMentee(AllocateRequest req) {
        groupRepository.findById(req.getMentorGroupId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Mentor group not found: " + req.getMentorGroupId()));
        return allocationRepository.save(MenteeAllocation.builder()
                .mentorGroupId(req.getMentorGroupId())
                .studentId(req.getStudentId())
                .studentName(req.getStudentName())
                .classLabel(req.getClassLabel())
                .active(true)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentorMeetingLog> listMeetings(Long groupId) {
        return groupId != null
                ? meetingRepository.findByMentorGroupIdOrderByMeetingDateDesc(groupId)
                : meetingRepository.findAll();
    }

    @Override
    @Transactional
    public MentorMeetingLog logMeeting(MeetingLogRequest req) {
        MentorGroup group = groupRepository.findById(req.getMentorGroupId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Mentor group not found: " + req.getMentorGroupId()));
        return meetingRepository.save(MentorMeetingLog.builder()
                .mentorGroupId(group.getId())
                .mentorId(req.getMentorId() != null ? req.getMentorId() : group.getMentorId())
                .meetingDate(req.getMeetingDate() != null ? req.getMeetingDate() : LocalDate.now())
                .topic(req.getTopic().trim())
                .notes(req.getNotes())
                .actionItems(req.getActionItems())
                .parentContacted(Boolean.TRUE.equals(req.getParentContacted()))
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentorRemark> listRemarks(Long studentId) {
        if (studentId != null) {
            return entityManager
                    .createQuery(
                            "SELECT r FROM MentorRemark r WHERE r.studentId = :sid ORDER BY r.id DESC",
                            MentorRemark.class)
                    .setParameter("sid", studentId)
                    .getResultList();
        }
        return entityManager
                .createQuery("SELECT r FROM MentorRemark r ORDER BY r.id DESC", MentorRemark.class)
                .getResultList();
    }

    @Override
    @Transactional
    public MentorRemark addRemark(RemarkRequest req) {
        MentorRemark remark = MentorRemark.builder()
                .studentId(req.getStudentId())
                .mentorId(req.getMentorId())
                .category(req.getCategory() != null && !req.getCategory().isBlank()
                        ? req.getCategory().trim().toUpperCase()
                        : "ACADEMIC")
                .remark(req.getRemark().trim())
                .sharedWithParent(req.getSharedWithParent() == null || req.getSharedWithParent())
                .build();
        entityManager.persist(remark);
        return remark;
    }
}