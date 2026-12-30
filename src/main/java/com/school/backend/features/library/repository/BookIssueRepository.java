package com.school.backend.features.library.repository;

import com.school.backend.features.library.entity.BookIssueRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookIssueRepository extends JpaRepository<BookIssueRecord, Long> {
    List<BookIssueRecord> findByReturnedFalseOrderByDueDateAsc();

    List<BookIssueRecord> findAllByOrderByIdDesc();
}