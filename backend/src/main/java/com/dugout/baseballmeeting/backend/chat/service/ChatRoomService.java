package com.dugout.baseballmeeting.backend.chat.service;

import com.dugout.baseballmeeting.backend.chat.domain.ChatRoom;
import com.dugout.baseballmeeting.backend.chat.domain.ChatRoomParticipant;
import com.dugout.baseballmeeting.backend.chat.repository.ChatRoomParticipantRepository;
import com.dugout.baseballmeeting.backend.chat.repository.ChatRoomRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomParticipantRepository participantRepository;

    public ChatRoomService(ChatRoomRepository chatRoomRepository, ChatRoomParticipantRepository participantRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.participantRepository = participantRepository;
    }

    @Transactional
    public ChatRoom createRoom(Long requesterId, Long opponentUserId, Long matchingPostId, String title) {
        ChatRoom room = chatRoomRepository.save(new ChatRoom(matchingPostId, title));
        participantRepository.save(new ChatRoomParticipant(room, requesterId));
        participantRepository.save(new ChatRoomParticipant(room, opponentUserId));
        return room;
    }

    @Transactional(readOnly = true)
    public List<ChatRoom> findRoomsForUser(Long userId) {
        return participantRepository.findByUserId(userId).stream()
                .map(ChatRoomParticipant::getRoom)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChatRoom getParticipatingRoom(Long roomId, Long requesterId) {
        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "채팅방을 찾을 수 없습니다."));
        assertParticipant(room.getId(), requesterId);
        return room;
    }

    @Transactional(readOnly = true)
    public List<String> getHistory(Long roomId, Long requesterId) {
        assertParticipant(roomId, requesterId);
        return List.of();
    }

    public void assertParticipant(Long roomId, Long requesterId) {
        if (!participantRepository.existsByRoom_IdAndUserId(roomId, requesterId)) {
            throw new AccessDeniedException("채팅방 참여자만 접근할 수 있습니다.");
        }
    }
}
