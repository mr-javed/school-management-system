package com.school.backend.features.events_gallery.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.events_gallery.dto.SchoolEventDtos.GalleryItemRequest;
import com.school.backend.features.events_gallery.dto.SchoolEventDtos.Request;
import com.school.backend.features.events_gallery.entity.EventGalleryItem;
import com.school.backend.features.events_gallery.entity.SchoolEvent;
import com.school.backend.features.events_gallery.repository.SchoolEventRepository;
import com.school.backend.features.events_gallery.service.SchoolEventService;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SchoolEventServiceImpl implements SchoolEventService {

    private final SchoolEventRepository eventRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public List<SchoolEvent> list() {
        return eventRepository.findAllByOrderByEventDateDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public SchoolEvent getById(Long id) {
        return eventRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public SchoolEvent getBySlug(String slug) {
        return eventRepository
                .findBySlugIgnoreCase(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + slug));
    }

    @Override
    @Transactional
    public SchoolEvent create(Request req) {
        String slug =
                (req.getSlug() != null && !req.getSlug().isBlank())
                        ? toSlug(req.getSlug())
                        : toSlug(req.getTitle()) + "-" + UUID.randomUUID().toString().substring(0, 6);

        SchoolEvent saved = eventRepository.save(SchoolEvent.builder()
                .title(req.getTitle().trim())
                .slug(slug)
                .category(req.getCategory() != null ? req.getCategory() : "GENERAL")
                .description(req.getDescription())
                .venue(req.getVenue())
                .eventDate(req.getEventDate())
                .coverImageUrl(req.getCoverImageUrl())
                .published(req.getPublished() == null || req.getPublished())
                .build());

        if (req.getGalleryUrls() != null) {
            for (String url : req.getGalleryUrls()) {
                if (url != null && !url.isBlank()) {
                    entityManager.persist(EventGalleryItem.builder()
                            .event(saved)
                            .mediaUrl(url.trim())
                            .mediaType("IMAGE")
                            .build());
                }
            }
        }
        return saved;
    }

    @Override
    @Transactional
    public SchoolEvent update(Long id, Request req) {
        SchoolEvent ev = getById(id);
        if (req.getTitle() != null && !req.getTitle().isBlank()) {
            ev.setTitle(req.getTitle().trim());
        }
        if (req.getCategory() != null) {
            ev.setCategory(req.getCategory());
        }
        if (req.getDescription() != null) {
            ev.setDescription(req.getDescription());
        }
        if (req.getVenue() != null) {
            ev.setVenue(req.getVenue());
        }
        if (req.getEventDate() != null) {
            ev.setEventDate(req.getEventDate());
        }
        if (req.getCoverImageUrl() != null) {
            ev.setCoverImageUrl(req.getCoverImageUrl());
        }
        if (req.getPublished() != null) {
            ev.setPublished(req.getPublished());
        }
        return eventRepository.save(ev);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        eventRepository.delete(getById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventGalleryItem> gallery(Long eventId) {
        getById(eventId);
        return entityManager
                .createQuery(
                        "SELECT g FROM EventGalleryItem g WHERE g.event.id = :eid ORDER BY g.id ASC",
                        EventGalleryItem.class)
                .setParameter("eid", eventId)
                .getResultList();
    }

    @Override
    @Transactional
    public EventGalleryItem addGalleryItem(Long eventId, GalleryItemRequest req) {
        SchoolEvent ev = getById(eventId);
        EventGalleryItem item = EventGalleryItem.builder()
                .event(ev)
                .mediaUrl(req.getMediaUrl().trim())
                .caption(req.getCaption())
                .mediaType(req.getMediaType() != null ? req.getMediaType() : "IMAGE")
                .build();
        entityManager.persist(item);
        return item;
    }

    private String toSlug(String input) {
        return input.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }
}