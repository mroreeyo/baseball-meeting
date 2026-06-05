package com.dugout.baseballmeeting.backend.service.auth;

public record AuthClaims(
        Long userId,
        String email,
        String nickname
) {
}
