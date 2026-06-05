package com.dugout.baseballmeeting.backend.chat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_rooms")
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "matching_post_id")
    private Long matchingPostId;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected ChatRoom() {
        // JPA 전용 생성자
    }

    public ChatRoom(Long matchingPostId, String title) {
        this.matchingPostId = matchingPostId;
        this.title = title;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getMatchingPostId() {
        return matchingPostId;
    }

    public String getTitle() {
        return title;
    }
}
