package com.dugout.baseballmeeting.backend.matching.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.dugout.baseballmeeting.backend.matching.domain.MatchingPost;
import com.dugout.baseballmeeting.backend.matching.repository.MatchingPostRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class MatchingPostServiceTest {

    @Mock
    private MatchingPostRepository repository;

    @Test
    void nonAuthorCannotUpdateMatchingPost() {
        MatchingPostService service = new MatchingPostService(repository);
        when(repository.findById(10L)).thenReturn(Optional.of(new MatchingPost(1L, "제목", "본문")));

        assertThatThrownBy(() -> service.update(10L, 2L, "수정", "수정 본문"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("작성자");
    }

    @Test
    void nonAuthorCannotMarkMatched() {
        MatchingPostService service = new MatchingPostService(repository);
        when(repository.findById(10L)).thenReturn(Optional.of(new MatchingPost(1L, "제목", "본문")));

        assertThatThrownBy(() -> service.markMatched(10L, 2L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("작성자");
    }
}
