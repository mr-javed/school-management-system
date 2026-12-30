package com.school.backend.features.events_gallery.repository;

import com.school.backend.features.events_gallery.entity.SchoolEvent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolEventRepository extends JpaRepository<SchoolEvent, Long> {
    Optional<SchoolEvent> findBySlugIgnoreCase(String slug);

    List<SchoolEvent> findAllByOrderByEventDateDesc();
}