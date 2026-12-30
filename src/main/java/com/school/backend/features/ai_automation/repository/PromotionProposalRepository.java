package com.school.backend.features.ai_automation.repository;

import com.school.backend.features.ai_automation.entity.PromotionProposal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionProposalRepository extends JpaRepository<PromotionProposal, Long> {
    List<PromotionProposal> findAllByOrderByCreatedAtDesc();

    List<PromotionProposal> findByStatusIgnoreCaseOrderByCreatedAtDesc(String status);
}