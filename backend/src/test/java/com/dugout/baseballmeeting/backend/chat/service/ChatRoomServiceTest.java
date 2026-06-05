package com.dugout.baseballmeeting.backend.chat.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.dugout.baseballmeeting.backend.chat.repository.ChatRoomParticipantRepository;
import com.dugout.baseballmeeting.backend.chat.repository.ChatRoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class ChatRoomServiceTest {

    @Mock
    private ChatRoomRepository chatRoomRepository;

    @Mock
    private ChatRoomParticipantRepository participantRepository;

    @Test
    void nonParticipantCannotReadHistory() {
        ChatRoomService service = new ChatRoomService(chatRoomRepository, participantRepository);
        when(participantRepository.existsByRoom_IdAndUserId(3L, 99L)).thenReturn(false);

        assertThatThrownBy(() -> service.getHistory(3L, 99L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("참여자");
    }
}
