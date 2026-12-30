package com.school.backend.features.school_profile.repository;

import com.school.backend.features.school_profile.entity.SchoolProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolProfileRepository extends JpaRepository<SchoolProfile, Long> {}