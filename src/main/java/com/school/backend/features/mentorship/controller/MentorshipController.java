package com.school.backend.features.mentorship.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.mentorship.dto.MentorshipDtos.AllocateRequest;
import com.school.backend.features.mentorship.dto.MentorshipDtos.GroupRequest;
import com.school.backend.features.mentorship.dto.MentorshipDtos.MeetingLogRequest;
import com.school.backend.features.mentorship.dto.MentorshipDtos.RemarkRequest;
import com.school.backend.features.mentorship.entity.MenteeAllocation;
import com.school.backend.features.mentorship.entity.MentorGroup;
import com.school.backend.features.mentorship.entity.MentorMeetingLog;
import com.school.backend.features.mentorship.entity.MentorRemark;
import com.school.backend.features.mentorship.service.MentorshipService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mentorship")
@RequiredArgsConstructor
public class MentorshipController {

    private final MentorshipService mentorshipService;

    @GetMapping("/groups")
    public ApiResponse<List<MentorGroup>> listGroups(
            @RequestParam(required = false) Long mentorId) {
        return ApiResponse.ok(mentorshipService.listGroups(mentorId));
    }

    @PostMapping("/groups")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','MENTOR','TEACHER')")
    public ApiResponse<MentorGroup> createGroup(@Valid @RequestBody GroupRequest request) {
        return ApiResponse.ok("Mentor group created", mentorshipService.createGroup(request));
    }

    @GetMapping("/allocations")
    public ApiResponse<List<MenteeAllocation>> listAllocations(
            @RequestParam(required = false) Long groupId,
            @RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(mentorshipService.listAllocations(groupId, studentId));
    }

    @PostMapping("/allocations")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','MENTOR','TEACHER')")
    public ApiResponse<MenteeAllocation> allocateMentee(
            @Valid @RequestBody AllocateRequest request) {
        return ApiResponse.ok("Mentee allocated", mentorshipService.allocateMentee(request));
    }

    @GetMapping("/meetings")
    public ApiResponse<List<MentorMeetingLog>> listMeetings(
            @RequestParam(required = false) Long groupId) {
        return ApiResponse.ok(mentorshipService.listMeetings(groupId));
    }

    @PostMapping("/meetings")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','MENTOR','TEACHER')")
    public ApiResponse<MentorMeetingLog> logMeeting(
            @Valid @RequestBody MeetingLogRequest request) {
        return ApiResponse.ok("Meeting log saved", mentorshipService.logMeeting(request));
    }

    @GetMapping("/remarks")
    public ApiResponse<List<MentorRemark>> listRemarks(
            @RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(mentorshipService.listRemarks(studentId));
    }

    @PostMapping("/remarks")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','MENTOR','TEACHER')")
    public ApiResponse<MentorRemark> addRemark(@Valid @RequestBody RemarkRequest request) {
        return ApiResponse.ok("Mentor remark saved", mentorshipService.addRemark(request));
    }
}