package com.wellcalm.report.repository;

import com.wellcalm.common.entity.MobileCrashLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface MobileCrashLogRepository extends JpaRepository<MobileCrashLog, Long> {
    
    @Modifying
    @Query("DELETE FROM MobileCrashLog m WHERE m.createdAt < :threshold")
    void deleteByCreatedAtBefore(@Param("threshold") LocalDateTime threshold);
}
