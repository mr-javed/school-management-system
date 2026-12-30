package com.school.backend.features.notices.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.notices.dto.NoticeDto.Request;
import com.school.backend.features.notices.entity.Notice;
import com.school.backend.features.notices.entity.NoticeAudience;
import com.school.backend.features.notices.entity.NoticePriority;
import com.school.backend.features.notices.repository.NoticeRepository;
import com.school.backend.features.notices.service.NoticeService;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NoticeManager implements NoticeService {

    private final NoticeRepository noticeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Notice> list() {
        return noticeRepository.findAllByOrderByIdDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Notice getById(Long id) {
        return noticeRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notice not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Notice getBySlug(String slug) {
        return noticeRepository
                .findBySlugIgnoreCase(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Notice not found: " + slug));
    }

    @Override
    @Transactional
    public Notice create(Request req) {
        String slug =
                (req.getSlug() != null && !req.getSlug().isBlank())
                        ? toSlug(req.getSlug())
                        : toSlug(req.getTitle()) + "-" + UUID.randomUUID().toString().substring(0, 6);

        return noticeRepository.save(Notice.builder()
                .title(req.getTitle().trim())
                .slug(slug)
                .contentMarkdown(req.getContentMarkdown())
                .audience(req.getAudience() != null ? req.getAudience() : NoticeAudience.ALL)
                .priority(req.getPriority() != null ? req.getPriority() : NoticePriority.NORMAL)
                .attachmentUrl(req.getAttachmentUrl())
                .publishDate(req.getPublishDate() != null ? req.getPublishDate() : LocalDate.now())
                .expiryDate(req.getExpiryDate())
                .published(req.getPublished() == null || req.getPublished())
                .build());
    }

    @Override
    @Transactional
    public Notice update(Long id, Request req) {
        Notice n = getById(id);
        if (req.getTitle() != null && !req.getTitle().isBlank()) {
            n.setTitle(req.getTitle().trim());
        }
        if (req.getContentMarkdown() != null) {
            n.setContentMarkdown(req.getContentMarkdown());
        }
        if (req.getAudience() != null) {
            n.setAudience(req.getAudience());
        }
        if (req.getPriority() != null) {
            n.setPriority(req.getPriority());
        }
        if (req.getAttachmentUrl() != null) {
            n.setAttachmentUrl(req.getAttachmentUrl());
        }
        if (req.getPublishDate() != null) {
            n.setPublishDate(req.getPublishDate());
        }
        if (req.getExpiryDate() != null) {
            n.setExpiryDate(req.getExpiryDate());
        }
        if (req.getPublished() != null) {
            n.setPublished(req.getPublished());
        }
        return noticeRepository.save(n);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        noticeRepository.delete(getById(id));
    }

    private String toSlug(String input) {
        return input.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }
}