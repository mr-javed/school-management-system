package com.school.backend.features.school_profile.repository;

import com.school.backend.features.school_profile.entity.SchoolSetting;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolSettingRepository extends JpaRepository<SchoolSetting, Long> {
    Optional<SchoolSetting> findBySettingKeyIgnoreCase(String settingKey);

    List<SchoolSetting> findByCategoryIgnoreCase(String category);
}