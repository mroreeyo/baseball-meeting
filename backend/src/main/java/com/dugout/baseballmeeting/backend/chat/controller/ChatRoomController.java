package com.dugout.baseballmeeting.backend.chat.controller;

import com.dugout.baseballmeeting.backend.chat.domain.ChatRoom;
import com.dugout.baseballmeeting.backend.chat.service.ChatRoomService;
import com.dugout.baseballmeeting.backend.service.auth.CustomUserDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatRoomController {

    private final ChatRoomService chatRoomService;

    public ChatRoomController(ChatRoomService chatRoomService) {
        this.chatRoomService = chatRoomService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatRoomResponse create(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody CreateChatRoomRequest request
    ) {
        return ChatRoomResponse.from(chatRoomService.createRoom(
                principal.getUserId(),
                request.opponentUserId(),
                request.matchingPostId(),
                request.title()
        ));
    }

    @GetMapping("/rooms")
    public List<ChatRoomResponse> rooms(@AuthenticationPrincipal CustomUserDetails principal) {
        return chatRoomService.findRoomsForUser(principal.getUserId()).stream().map(ChatRoomResponse::from).toList();
    }

    @GetMapping("/rooms/{roomId}")
    public ChatRoomResponse room(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long roomId) {
        return ChatRoomResponse.from(chatRoomService.getParticipatingRoom(roomId, principal.getUserId()));
    }

    @GetMapping("/history")
    public ChatHistoryResponse history(@AuthenticationPrincipal CustomUserDetails principal, @RequestParam Long roomId) {
        return new ChatHistoryResponse(roomId, chatRoomService.getHistory(roomId, principal.getUserId()));
    }

    public record CreateChatRoomRequest(
            @NotNull Long opponentUserId,
            Long matchingPostId,
            @NotBlank String title
    ) {
    }

    public record ChatRoomResponse(
            Long id,
            Long matchingPostId,
            String title
    ) {
        public static ChatRoomResponse from(ChatRoom room) {
            return new ChatRoomResponse(room.getId(), room.getMatchingPostId(), room.getTitle());
        }
    }

    public record ChatHistoryResponse(Long roomId, List<String> messages) {
    }
}
