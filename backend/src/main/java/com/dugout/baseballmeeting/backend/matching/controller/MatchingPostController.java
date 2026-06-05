package com.dugout.baseballmeeting.backend.matching.controller;

import com.dugout.baseballmeeting.backend.matching.domain.MatchingPost;
import com.dugout.baseballmeeting.backend.matching.service.MatchingPostService;
import com.dugout.baseballmeeting.backend.service.auth.CustomUserDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/matching-post")
public class MatchingPostController {

    private final MatchingPostService matchingPostService;

    public MatchingPostController(MatchingPostService matchingPostService) {
        this.matchingPostService = matchingPostService;
    }

    @GetMapping
    public List<MatchingPostResponse> list() {
        return matchingPostService.findAll().stream().map(MatchingPostResponse::from).toList();
    }

    @GetMapping("/{postIdx}")
    public MatchingPostResponse detail(@PathVariable Long postIdx) {
        return MatchingPostResponse.from(matchingPostService.findById(postIdx));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatchingPostResponse create(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody MatchingPostRequest request
    ) {
        return MatchingPostResponse.from(matchingPostService.create(principal.getUserId(), request.title(), request.content()));
    }

    @PatchMapping("/{postIdx}")
    public MatchingPostResponse update(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long postIdx,
            @Valid @RequestBody MatchingPostRequest request
    ) {
        return MatchingPostResponse.from(matchingPostService.update(postIdx, principal.getUserId(), request.title(), request.content()));
    }

    @DeleteMapping("/{postIdx}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long postIdx) {
        matchingPostService.delete(postIdx, principal.getUserId());
    }

    @PatchMapping("/{postIdx}/matched")
    public MatchingPostResponse matched(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long postIdx) {
        return MatchingPostResponse.from(matchingPostService.markMatched(postIdx, principal.getUserId()));
    }

    public record MatchingPostRequest(
            @NotBlank String title,
            @NotBlank String content
    ) {
    }

    public record MatchingPostResponse(
            Long id,
            Long authorId,
            String title,
            String content,
            String status
    ) {
        public static MatchingPostResponse from(MatchingPost post) {
            return new MatchingPostResponse(post.getId(), post.getAuthorId(), post.getTitle(), post.getContent(), post.getStatus());
        }
    }
}
