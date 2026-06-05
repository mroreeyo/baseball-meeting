package com.dugout.baseballmeeting.backend.config.security;

import java.time.OffsetDateTime;

public record SecurityErrorResponse(
        String timestamp,
        int status,
        String code,
        String message,
        String path
) {
    public static SecurityErrorResponse of(int status, String code, String message, String path) {
        return new SecurityErrorResponse(OffsetDateTime.now().toString(), status, code, message, path);
    }
}
