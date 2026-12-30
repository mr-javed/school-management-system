package com.school.backend.features.facilities.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.facilities.dto.FacilityDto.Request;
import com.school.backend.features.facilities.entity.Facility;
import com.school.backend.features.facilities.entity.FacilityFeature;
import com.school.backend.features.facilities.entity.FacilityImage;
import com.school.backend.features.facilities.repository.FacilityRepository;
import com.school.backend.features.facilities.service.FacilityService;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FacilityManager implements FacilityService {

    private final FacilityRepository facilityRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public List<Facility> list() {
        return facilityRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Facility getById(Long id) {
        return facilityRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facility not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Facility getBySlug(String slug) {
        return facilityRepository
                .findBySlugIgnoreCase(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Facility not found: " + slug));
    }

    @Override
    @Transactional
    public Facility create(Request req) {
        String slug =
                (req.getSlug() != null && !req.getSlug().isBlank())
                        ? toSlug(req.getSlug())
                        : toSlug(req.getName()) + "-" + UUID.randomUUID().toString().substring(0, 6);

        Facility saved = facilityRepository.save(Facility.builder()
                .name(req.getName().trim())
                .slug(slug)
                .category(req.getCategory())
                .location(req.getLocation())
                .capacity(req.getCapacity())
                .description(req.getDescription())
                .coverImageUrl(req.getCoverImageUrl())
                .active(req.getActive() == null || req.getActive())
                .build());

        if (req.getFeatures() != null) {
            for (String f : req.getFeatures()) {
                if (f != null && !f.isBlank()) {
                    entityManager.persist(FacilityFeature.builder()
                            .facility(saved)
                            .featureText(f.trim())
                            .build());
                }
            }
        }
        if (req.getImageUrls() != null) {
            for (String url : req.getImageUrls()) {
                if (url != null && !url.isBlank()) {
                    entityManager.persist(FacilityImage.builder()
                            .facility(saved)
                            .imageUrl(url.trim())
                            .build());
                }
            }
        }
        return saved;
    }

    @Override
    @Transactional
    public Facility update(Long id, Request req) {
        Facility f = getById(id);
        if (req.getName() != null && !req.getName().isBlank()) {
            f.setName(req.getName().trim());
        }
        if (req.getCategory() != null) {
            f.setCategory(req.getCategory());
        }
        if (req.getLocation() != null) {
            f.setLocation(req.getLocation());
        }
        if (req.getCapacity() != null) {
            f.setCapacity(req.getCapacity());
        }
        if (req.getDescription() != null) {
            f.setDescription(req.getDescription());
        }
        if (req.getCoverImageUrl() != null) {
            f.setCoverImageUrl(req.getCoverImageUrl());
        }
        if (req.getActive() != null) {
            f.setActive(req.getActive());
        }
        return facilityRepository.save(f);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        facilityRepository.delete(getById(id));
    }

    private String toSlug(String input) {
        return input.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }
}