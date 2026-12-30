package com.school.backend.features.events_gallery.service;

import com.school.backend.features.events_gallery.dto.SchoolEventDtos.GalleryItemRequest;
import com.school.backend.features.events_gallery.dto.SchoolEventDtos.Request;
import com.school.backend.features.events_gallery.entity.EventGalleryItem;
import com.school.backend.features.events_gallery.entity.SchoolEvent;
import java.util.List;

public interface SchoolEventService {

    List<SchoolEvent> list();

    SchoolEvent getById(Long id);

    SchoolEvent getBySlug(String slug);

    SchoolEvent create(Request req);

    SchoolEvent update(Long id, Request req);

    void delete(Long id);

    List<EventGalleryItem> gallery(Long eventId);

    EventGalleryItem addGalleryItem(Long eventId, GalleryItemRequest req);
}