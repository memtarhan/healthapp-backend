package com.wellcalm.core.security;

import com.wellcalm.common.entity.UserRole;
import com.wellcalm.common.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.List;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private static final Logger log = LoggerFactory.getLogger(WebSocketAuthInterceptor.class);
    private final JwtTokenProvider jwtTokenProvider;

    public WebSocketAuthInterceptor(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            List<String> authHeaders = accessor.getNativeHeader("Authorization");
            String token = null;

            if (authHeaders != null && !authHeaders.isEmpty()) {
                String header = authHeaders.get(0);
                if (header != null && header.startsWith("Bearer ")) {
                    token = header.substring(7);
                }
            }

            if (token == null || !jwtTokenProvider.validateToken(token)) {
                log.warn("WebSocket CONNECT rejected: invalid or missing JWT token");
                throw new org.springframework.security.access.AccessDeniedException(
                        "WebSocket bağlantısı için geçerli bir token gereklidir");
            }

            Long userId = jwtTokenProvider.getIdFromToken(token);
            UserRole role = jwtTokenProvider.getRoleFromToken(token);
            String email = jwtTokenProvider.getEmailFromToken(token);

            accessor.setUser(new ChatPrincipal(userId, email, role));
            log.debug("WebSocket CONNECT authorized for userId={}", userId);
        }

        return message;
    }

    /**
     * Principal implementation carrying userId, email and role from JWT.
     */
    public record ChatPrincipal(Long userId, String email, UserRole role) implements Principal {
        @Override
        public String getName() {
            return String.valueOf(userId);
        }
    }
}
