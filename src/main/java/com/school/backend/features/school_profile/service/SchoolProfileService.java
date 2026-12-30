package com.school.backend.features.school_profile.service;

import com.school.backend.features.school_profile.dto.SchoolProfileDto.BranchRequest;
import com.school.backend.features.school_profile.dto.SchoolProfileDto.Request;
import com.school.backend.features.school_profile.entity.SchoolBranch;
import com.school.backend.features.school_profile.entity.SchoolProfile;
import java.util.List;

public interface SchoolProfileService {

    SchoolProfile getProfile();

    SchoolProfile upsertProfile(Request req);

    List<SchoolBranch> listBranches();

    SchoolBranch createBranch(BranchRequest req);

    SchoolBranch updateBranch(Long id, BranchRequest req);

    void deleteBranch(Long id);
}