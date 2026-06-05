package com.dugout.baseballmeeting.backend.home.controller;

import com.dugout.baseballmeeting.backend.service.auth.CustomUserDetails;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/home")
public class HomeController {

    @GetMapping("/ranking")
    public Map<String, Object> ranking() {
        return Map.of("items", List.of(), "source", "public");
    }

    @GetMapping("/news-fetch")
    public Map<String, Object> newsFetch() {
        return Map.of("items", List.of(), "source", "public");
    }

    @GetMapping("/calendar-games")
    public Map<String, Object> calendarGames() {
        return Map.of("items", List.of(), "source", "public");
    }

    @GetMapping("/entry-banner")
    public Map<String, Object> entryBanner(@AuthenticationPrincipal CustomUserDetails principal) {
        return Map.of(
                "message", "로그인 사용자를 위한 홈 배너입니다.",
                "userId", principal.getUserId()
        );
    }

    @GetMapping("/recent-matching-posts")
    public Map<String, Object> recentMatchingPosts(@AuthenticationPrincipal CustomUserDetails principal) {
        return Map.of(
                "items", List.of(),
                "userId", principal.getUserId()
        );
    }
}
