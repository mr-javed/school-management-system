package com.school.backend.features.media.dto;

import lombok.Builder;
import lombok.Data;

public class MediaDtos {

    @Data
    @Builder
    public static class Request {
        private String folder;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String fileName;
        private String folder;
        private String contentType;
        private Long sizeBytes;
        private String url;
        private String storageProvider;
    }
}