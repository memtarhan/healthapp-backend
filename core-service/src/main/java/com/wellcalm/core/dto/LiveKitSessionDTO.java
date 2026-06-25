package com.wellcalm.core.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class LiveKitSessionDTO {
    private Long id;
    private Long appointmentId;
    private String roomId;
    private String liveKitToken;
    private String liveKitServerUrl;
    private String status;
}