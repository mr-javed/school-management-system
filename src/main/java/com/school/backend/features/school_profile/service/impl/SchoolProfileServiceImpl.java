package com.school.backend.features.school_profile.service.impl;

import com.school.backend.common.exception.DuplicateResourceException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.school_profile.dto.SchoolProfileDto.BranchRequest;
import com.school.backend.features.school_profile.dto.SchoolProfileDto.Request;
import com.school.backend.features.school_profile.entity.SchoolBranch;
import com.school.backend.features.school_profile.entity.SchoolProfile;
import com.school.backend.features.school_profile.repository.SchoolBranchRepository;
import com.school.backend.features.school_profile.repository.SchoolProfileRepository;
import com.school.backend.features.school_profile.service.SchoolProfileService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SchoolProfileServiceImpl implements SchoolProfileService {

    private final SchoolProfileRepository schoolProfileRepository;
    private final SchoolBranchRepository schoolBranchRepository;

    @Override
    @Transactional(readOnly = true)
    public SchoolProfile getProfile() {
        return schoolProfileRepository.findAll().stream()
                .findFirst()
                .orElseGet(() -> SchoolProfile.builder()
                        .name("Voithox International School")
                        .country("India")
                        .build());
    }

    @Override
    @Transactional
    public SchoolProfile upsertProfile(Request req) {
        SchoolProfile profile = schoolProfileRepository.findAll().stream()
                .findFirst()
                .orElseGet(SchoolProfile::new);

        profile.setName(req.getName().trim());
        profile.setTagline(req.getTagline());
        profile.setAffiliationCode(req.getAffiliationCode());
        profile.setBoardName(req.getBoardName());
        profile.setEstablishedYear(req.getEstablishedYear());
        profile.setEmail(req.getEmail());
        profile.setPhone(req.getPhone());
        profile.setWebsite(req.getWebsite());
        profile.setAddress(req.getAddress());
        profile.setCity(req.getCity());
        profile.setState(req.getState());
        profile.setCountry(req.getCountry());
        profile.setPostalCode(req.getPostalCode());
        profile.setLogoUrl(req.getLogoUrl());
        profile.setDarkLogoUrl(req.getDarkLogoUrl());
        profile.setAboutText(req.getAboutText());

        return schoolProfileRepository.save(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SchoolBranch> listBranches() {
        return schoolBranchRepository.findAll();
    }

    @Override
    @Transactional
    public SchoolBranch createBranch(BranchRequest req) {
        if (schoolBranchRepository.existsByCodeIgnoreCase(req.getCode().trim())) {
            throw new DuplicateResourceException("Branch code already exists: " + req.getCode());
        }
        SchoolBranch branch = SchoolBranch.builder()
                .name(req.getName().trim())
                .code(req.getCode().trim().toUpperCase())
                .address(req.getAddress())
                .city(req.getCity())
                .state(req.getState())
                .phone(req.getPhone())
                .email(req.getEmail())
                .principalName(req.getPrincipalName())
                .mainBranch(Boolean.TRUE.equals(req.getMainBranch()))
                .active(req.getActive() == null || req.getActive())
                .build();
        return schoolBranchRepository.save(branch);
    }

    @Override
    @Transactional
    public SchoolBranch updateBranch(Long id, BranchRequest req) {
        SchoolBranch branch = schoolBranchRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with id " + id));
        branch.setName(req.getName().trim());
        branch.setCode(req.getCode().trim().toUpperCase());
        branch.setAddress(req.getAddress());
        branch.setCity(req.getCity());
        branch.setState(req.getState());
        branch.setPhone(req.getPhone());
        branch.setEmail(req.getEmail());
        branch.setPrincipalName(req.getPrincipalName());
        if (req.getMainBranch() != null) {
            branch.setMainBranch(req.getMainBranch());
        }
        if (req.getActive() != null) {
            branch.setActive(req.getActive());
        }
        return schoolBranchRepository.save(branch);
    }

    @Override
    @Transactional
    public void deleteBranch(Long id) {
        SchoolBranch branch = schoolBranchRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with id " + id));
        schoolBranchRepository.delete(branch);
    }
}