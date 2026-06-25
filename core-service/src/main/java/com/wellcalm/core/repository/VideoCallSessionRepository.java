package com.wellcalm.core.repository;

import com.wellcalm.common.entity.VideoCallSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VideoCallSessionRepository extends JpaRepository<VideoCallSession, Long> {

    Optional<VideoCallSession> findFirstByAppointmentIdOrderByIdDesc(Long appointmentId);

    /**
     * Pessimistic lock query — blocks concurrent access to prevent race conditions.
     * When two users call startSession simultaneously, the second one waits until
     * the first transaction commits, then sees the newly created session.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM VideoCallSession v WHERE v.appointment.id = :appointmentId ORDER BY v.id DESC LIMIT 1")
    Optional<VideoCallSession> findByAppointmentIdForUpdate(@Param("appointmentId") Long appointmentId);

    List<VideoCallSession> findByPatientIdOrderByCreatedAtDesc(Long patientId);

    List<VideoCallSession> findByExpertIdOrderByCreatedAtDesc(Long expertId);
}
