package com.wellcalm.core.dto;

import java.time.LocalDateTime;

public record ConversationDTO(
        Long partnerId,
        String partnerName,
        String partnerRole,
        String lastMessage,
        LocalDateTime lastMessageAt,
        long unreadCount
) {}
