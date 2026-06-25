package com.wellcalm.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobileCrashLogDTO {
    private Long id;
    private String errorMessage;
    private String stackTrace;
    private String deviceInfo;
    private Boolean isFatal;
    private LocalDateTime createdAt;
}
