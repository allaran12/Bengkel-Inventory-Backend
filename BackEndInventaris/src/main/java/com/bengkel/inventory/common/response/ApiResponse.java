package com.bengkel.inventory.common.response;

import java.time.Instant;

public record ApiResponse<T>(Instant timestamp, int status, boolean success, String message, T data) {

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(Instant.now(), 200, true, message, data);
    }

    public static <T> ApiResponse<T> created(String message, T data) {
        return new ApiResponse<>(Instant.now(), 201, true, message, data);
    }
}
