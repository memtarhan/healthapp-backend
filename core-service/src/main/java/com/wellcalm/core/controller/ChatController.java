package com.wellcalm.core.controller;

import com.wellcalm.common.entity.UserRole;
import com.wellcalm.common.security.JwtAuthenticationFilter;
import com.wellcalm.core.dto.ChatMessageDTO;
import com.wellcalm.core.dto.ConversationDTO;
import com.wellcalm.core.dto.SendMessageRequest;
import com.wellcalm.core.security.WebSocketAuthInterceptor;
import com.wellcalm.core.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    // ========================
    // WebSocket endpoints
    // ========================

//    @MessageMapping("/chat/{patientUserId}/{expertUserId}")
//    public void sendMessage(
//            @DestinationVariable Long patientUserId,
//            @DestinationVariable Long expertUserId,
//            SendMessageRequest request,
//            Principal principal) {
//
//        WebSocketAuthInterceptor.ChatPrincipal chatPrincipal =
//                (WebSocketAuthInterceptor.ChatPrincipal) principal;
//
//        Long senderId = chatPrincipal.userId();
//        UserRole senderRole = chatPrincipal.role();
//
//        // Verify sender is one of the two parties in the conversation
//        if (!senderId.equals(patientUserId) && !senderId.equals(expertUserId)) {
//            log.warn("Unauthorized message attempt: senderId={} for room {}-{}", senderId, patientUserId, expertUserId);
//            return;
//        }
//
//        ChatMessageDTO saved = chatService.saveMessage(
//                patientUserId, expertUserId, senderId, senderRole, request.content());
//
//        // Broadcast to both parties
//        String destination = "/topic/chat/" + patientUserId + "/" + expertUserId;
//        messagingTemplate.convertAndSend(destination, saved);
//        log.debug("Message sent to {}", destination);
//    }

    // ========================
    // REST endpoints
    // ========================

    // 🚀 NEW: Standard REST POST for sending messages
    @PostMapping("/api/chat/{patientUserId}/{expertUserId}/send")
    public ResponseEntity<ChatMessageDTO> sendRestMessage(
            @PathVariable Long patientUserId,
            @PathVariable Long expertUserId,
            @RequestBody SendMessageRequest request) {

        Long senderId = getCurrentUserId();
        UserRole senderRole = getCurrentUserRole();

        // Verify sender is one of the two parties
        if (!senderId.equals(patientUserId) && !senderId.equals(expertUserId)) {
            log.warn("Unauthorized REST message attempt: senderId={} for room {}-{}", senderId, patientUserId, expertUserId);
            return ResponseEntity.status(403).build();
        }

        // Save using your existing service method
        ChatMessageDTO saved = chatService.saveMessage(
                patientUserId, expertUserId, senderId, senderRole, request.content());

        return ResponseEntity.ok(saved);
    }

    @GetMapping("/api/chat/conversations")
    public ResponseEntity<List<ConversationDTO>> getConversations() {
        Long userId = getCurrentUserId();
        UserRole role = getCurrentUserRole();
        return ResponseEntity.ok(chatService.getConversations(userId, role));
    }

    @GetMapping("/api/chat/{patientUserId}/{expertUserId}/messages")
    public ResponseEntity<Page<ChatMessageDTO>> getMessages(
            @PathVariable Long patientUserId,
            @PathVariable Long expertUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {

        Long currentUserId = getCurrentUserId();
        // Only parties in the conversation can read messages
        if (!currentUserId.equals(patientUserId) && !currentUserId.equals(expertUserId)) {
            return ResponseEntity.status(403).build();
        }

        PageRequest pageable = PageRequest.of(page, size, Sort.by("sentAt").descending());
        return ResponseEntity.ok(chatService.getMessages(patientUserId, expertUserId, pageable));
    }

    @PostMapping("/api/chat/{patientUserId}/{expertUserId}/read")
    public ResponseEntity<Map<String, Boolean>> markAsRead(
            @PathVariable Long patientUserId,
            @PathVariable Long expertUserId) {

        Long currentUserId = getCurrentUserId();
        chatService.markAsRead(patientUserId, expertUserId, currentUserId);
        return ResponseEntity.ok(Map.of("success", true));
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof JwtAuthenticationFilter.UserDetailsImpl ud) {
            return ud.getId();
        }
        throw new org.springframework.security.access.AccessDeniedException("Kimlik doğrulanmamış");
    }

    private UserRole getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof JwtAuthenticationFilter.UserDetailsImpl ud) {
            return ud.getRole();
        }
        throw new org.springframework.security.access.AccessDeniedException("Kimlik doğrulanmamış");
    }
}
