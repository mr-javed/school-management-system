package com.school.backend.features.ai_automation.repository;

import com.school.backend.features.ai_automation.entity.AiDraft;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiDraftRepository extends JpaRepository<AiDraft, Long> {
    List<AiDraft> findByDraftTypeIgnoreCaseOrderByCreatedAtDesc(String draftType);

    List<AiDraft> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<AiDraft> findAllByOrderByCreatedAtDesc();
}