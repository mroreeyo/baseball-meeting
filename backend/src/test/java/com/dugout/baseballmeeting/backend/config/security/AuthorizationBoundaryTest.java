package com.dugout.baseballmeeting.backend.config.security;

import static org.hamcrest.Matchers.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dugout.baseballmeeting.backend.chat.domain.ChatRoom;
import com.dugout.baseballmeeting.backend.chat.domain.ChatRoomParticipant;
import com.dugout.baseballmeeting.backend.chat.repository.ChatRoomParticipantRepository;
import com.dugout.baseballmeeting.backend.chat.repository.ChatRoomRepository;
import com.dugout.baseballmeeting.backend.matching.domain.MatchingPost;
import com.dugout.baseballmeeting.backend.matching.repository.MatchingPostRepository;
import com.dugout.baseballmeeting.backend.service.auth.AuthClaims;
import com.dugout.baseballmeeting.backend.service.auth.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthorizationBoundaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtProvider jwtProvider;

    @Autowired
    private MatchingPostRepository matchingPostRepository;

    @Autowired
    private ChatRoomRepository chatRoomRepository;

    @Autowired
    private ChatRoomParticipantRepository participantRepository;

    @Test
    void nonAuthorMatchingUpdateReturns403Json() throws Exception {
        MatchingPost post = matchingPostRepository.save(new MatchingPost(1L, "직관 메이트", "같이 야구 봐요"));
        String token = jwtProvider.createAccessToken(new AuthClaims(2L, "other@example.com", "다른팬"));

        mockMvc.perform(patch("/matching-post/{postIdx}", post.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"수정\",\"content\":\"수정 본문\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", equalTo(403)))
                .andExpect(jsonPath("$.code", equalTo("AUTH_FORBIDDEN")))
                .andExpect(jsonPath("$.path", equalTo("/matching-post/" + post.getId())));
    }

    @Test
    void nonParticipantChatRoomReturns403Json() throws Exception {
        ChatRoom room = chatRoomRepository.save(new ChatRoom(10L, "직관 채팅방"));
        participantRepository.save(new ChatRoomParticipant(room, 1L));
        String token = jwtProvider.createAccessToken(new AuthClaims(2L, "other@example.com", "다른팬"));

        mockMvc.perform(get("/api/chat/rooms/{roomId}", room.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", equalTo(403)))
                .andExpect(jsonPath("$.code", equalTo("AUTH_FORBIDDEN")))
                .andExpect(jsonPath("$.path", equalTo("/api/chat/rooms/" + room.getId())));
    }
}
