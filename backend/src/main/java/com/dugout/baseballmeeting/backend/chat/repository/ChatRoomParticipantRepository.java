package com.dugout.baseballmeeting.backend.chat.repository;

import com.dugout.baseballmeeting.backend.chat.domain.ChatRoomParticipant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRoomParticipantRepository extends JpaRepository<ChatRoomParticipant, Long> {

    boolean existsByRoom_IdAndUserId(Long roomId, Long userId);

    List<ChatRoomParticipant> findByUserId(Long userId);
}
