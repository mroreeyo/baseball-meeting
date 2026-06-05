package com.dugout.baseballmeeting.backend.matching.service;

import com.dugout.baseballmeeting.backend.matching.domain.MatchingPost;
import com.dugout.baseballmeeting.backend.matching.repository.MatchingPostRepository;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class MatchingPostService {

    private final MatchingPostRepository matchingPostRepository;

    public MatchingPostService(MatchingPostRepository matchingPostRepository) {
        this.matchingPostRepository = matchingPostRepository;
    }

    @Transactional
    public MatchingPost create(Long authorId, String title, String content) {
        return matchingPostRepository.save(new MatchingPost(authorId, title, content));
    }

    @Transactional(readOnly = true)
    public List<MatchingPost> findAll() {
        return matchingPostRepository.findAll();
    }

    @Transactional(readOnly = true)
    public MatchingPost findById(Long postId) {
        return getPost(postId);
    }

    @Transactional
    public MatchingPost update(Long postId, Long requesterId, String title, String content) {
        MatchingPost post = getPost(postId);
        assertAuthor(post, requesterId);
        post.update(title, content);
        return post;
    }

    @Transactional
    public void delete(Long postId, Long requesterId) {
        MatchingPost post = getPost(postId);
        assertAuthor(post, requesterId);
        matchingPostRepository.delete(post);
    }

    @Transactional
    public MatchingPost markMatched(Long postId, Long requesterId) {
        MatchingPost post = getPost(postId);
        assertAuthor(post, requesterId);
        post.markMatched();
        return post;
    }

    private MatchingPost getPost(Long postId) {
        return matchingPostRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "매칭글을 찾을 수 없습니다."));
    }

    private void assertAuthor(MatchingPost post, Long requesterId) {
        if (!post.getAuthorId().equals(requesterId)) {
            throw new AccessDeniedException("매칭글 작성자만 변경할 수 있습니다.");
        }
    }
}
