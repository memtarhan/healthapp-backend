package com.wellcalm.report.service;

import com.wellcalm.common.dto.MobileCrashLogDTO;
import com.wellcalm.common.entity.MobileCrashLog;
import com.wellcalm.report.repository.MobileCrashLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class MobileCrashLogService {

    private final MobileCrashLogRepository repository;

    @Transactional
    public MobileCrashLogDTO saveCrashLog(MobileCrashLogDTO dto) {
        MobileCrashLog logEntity = MobileCrashLog.builder()
                .errorMessage(dto.getErrorMessage())
                .stackTrace(dto.getStackTrace())
                .deviceInfo(dto.getDeviceInfo())
                .isFatal(dto.getIsFatal())
                .build();
        
        logEntity = repository.save(logEntity);
        log.info("Saved new mobile crash log, ID: {}", logEntity.getId());
        
        return toDTO(logEntity);
    }

    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void deleteOldCrashLogs() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(7);
        repository.deleteByCreatedAtBefore(threshold);
        log.info("Deleted mobile crash logs older than 7 days (threshold: {})", threshold);
    }

    private MobileCrashLogDTO toDTO(MobileCrashLog entity) {
        return MobileCrashLogDTO.builder()
                .id(entity.getId())
                .errorMessage(entity.getErrorMessage())
                .stackTrace(entity.getStackTrace())
                .deviceInfo(entity.getDeviceInfo())
                .isFatal(entity.getIsFatal())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
