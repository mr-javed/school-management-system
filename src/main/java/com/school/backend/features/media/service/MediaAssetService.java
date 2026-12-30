package com.school.backend.features.media.service;

import com.school.backend.features.media.dto.MediaDtos.Response;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface MediaAssetService {

    Response upload(MultipartFile file, String folder);

    List<Response> list(String folder);

    void delete(Long id);
}