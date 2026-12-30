package com.school.backend.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private ApiError error;
    private ApiMeta meta;

    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .meta(ApiMeta.builder().build())
                .build();
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .meta(ApiMeta.builder().build())
                .build();
    }

    public static <T> ApiResponse<T> fail(ApiError error, String path) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(error != null ? error.getMessage() : "Request failed")
                .error(error)
                .meta(ApiMeta.builder().path(path).build())
                .build();
    }
}