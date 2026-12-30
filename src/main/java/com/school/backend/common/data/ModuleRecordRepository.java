package com.school.backend.common.data;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModuleRecordRepository extends JpaRepository<ModuleRecord, Long> {
    Page<ModuleRecord> findByModuleKeyIgnoreCase(String moduleKey, Pageable pageable);

    Optional<ModuleRecord> findByIdAndModuleKeyIgnoreCase(Long id, String moduleKey);
}