package com.school.backend.features.notices.service;

import com.school.backend.features.notices.dto.NoticeDto.Request;
import com.school.backend.features.notices.entity.Notice;
import java.util.List;

public interface NoticeService {

    List<Notice> list();

    Notice getById(Long id);

    Notice getBySlug(String slug);

    Notice create(Request req);

    Notice update(Long id, Request req);

    void delete(Long id);
}