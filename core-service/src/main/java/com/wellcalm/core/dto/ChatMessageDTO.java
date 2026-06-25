package com.wellcalm.core.dto;

import com.wellcalm.common.entity.UserRole;
import java.time.LocalDateTime;

public record ChatMessageDTO(
        Long id,
        Long patientUserId,
        Long expertUserId,
        Long senderId,
        UserRole senderRole,
        String content,
        LocalDateTime sentAt,
        LocalDateTime readAt
) {}
