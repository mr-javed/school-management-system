package com.school.backend.features.notices.repository;

import com.school.backend.features.notices.entity.Notice;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    Optional<Notice> findBySlugIgnoreCase(String slug);

    List<Notice> findAllByOrderByIdDesc();
}