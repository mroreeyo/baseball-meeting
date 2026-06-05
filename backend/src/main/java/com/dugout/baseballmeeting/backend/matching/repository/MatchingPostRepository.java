package com.dugout.baseballmeeting.backend.matching.repository;

import com.dugout.baseballmeeting.backend.matching.domain.MatchingPost;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchingPostRepository extends JpaRepository<MatchingPost, Long> {
}
