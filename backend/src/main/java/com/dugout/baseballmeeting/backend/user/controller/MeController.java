package com.dugout.baseballmeeting.backend.user.controller;

import com.dugout.baseballmeeting.backend.service.auth.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class MeController {

    @GetMapping
    public MeResponse me(@AuthenticationPrincipal CustomUserDetails principal) {
        return new MeResponse(
                principal.getUserId(),
                principal.getEmail(),
                principal.getNickname(),
                true
        );
    }

    public record MeResponse(
            Long id,
            String email,
            String nickname,
            boolean onboardingCompleted
    ) {
    }
}
