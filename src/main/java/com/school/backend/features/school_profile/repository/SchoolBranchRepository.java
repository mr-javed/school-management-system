package com.school.backend.features.school_profile.repository;

import com.school.backend.features.school_profile.entity.SchoolBranch;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolBranchRepository extends JpaRepository<SchoolBranch, Long> {
    Optional<SchoolBranch> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);
}