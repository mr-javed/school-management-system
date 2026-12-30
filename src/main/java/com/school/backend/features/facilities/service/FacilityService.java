package com.school.backend.features.facilities.service;

import com.school.backend.features.facilities.dto.FacilityDto.Request;
import com.school.backend.features.facilities.entity.Facility;
import java.util.List;

public interface FacilityService {

    List<Facility> list();

    Facility getById(Long id);

    Facility getBySlug(String slug);

    Facility create(Request req);

    Facility update(Long id, Request req);

    void delete(Long id);
}