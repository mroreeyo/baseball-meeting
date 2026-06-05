package com.dugout.baseballmeeting.backend.chat.repository;

import com.dugout.baseballmeeting.backend.chat.domain.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
}
