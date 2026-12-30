package com.school.backend.features.class_representatives.repository;

import com.school.backend.features.class_representatives.entity.CrIssueTicket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CrIssueTicketRepository extends JpaRepository<CrIssueTicket, Long> {
    List<CrIssueTicket> findByClassIdOrderByIdDesc(Long classId);
}