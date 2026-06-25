package com.wellcalm.core.service;

import com.wellcalm.common.dto.VideoCallSessionDTO;
import com.wellcalm.common.entity.Appointment;
import com.wellcalm.common.entity.AppointmentStatus;
import com.wellcalm.common.entity.UserRole;
import com.wellcalm.common.entity.UserSessionCredit;
import com.wellcalm.common.entity.VideoCallSession;
import com.wellcalm.common.event.SessionCompletedEvent;
import com.wellcalm.core.repository.AppointmentRepository;
import com.wellcalm.core.repository.SystemSettingsRepository;
import com.wellcalm.core.repository.UserSessionCreditRepository;
import com.wellcalm.core.repository.VideoCallSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoCallService {

    private final VideoCallSessionRepository videoCallSessionRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserSessionCreditRepository userSessionCreditRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final SystemSettingsRepository systemSettingsRepository;

    /**
     * Start or join a video call session.
     *
     * Logic:
     * - No active session (or previous ended) → create new session, caller is "callee" (waits)
     * - Active session exists (endTime null) → join it, caller is "caller" (calls the other peer)
     *
     * Uses pessimistic locking to prevent race conditions when both users enter simultaneously.
     *
     * @param appointmentId the appointment ID
     * @param role "patient" or "expert"
     */
    @Transactional
    public VideoCallSessionDTO startSession(Long appointmentId, String role) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        // Check if the appointment's scheduled end time has already passed
        if (LocalDateTime.now().isAfter(appointment.getEndTime())) {
            throw new RuntimeException("Appointment time is over, cannot join the session");
        }

        // Pessimistic lock — second concurrent call waits until first commits
        VideoCallSession existing = videoCallSessionRepository
                .findByAppointmentIdForUpdate(appointmentId)
                .orElse(null);

        if (existing == null || existing.getEndTime() != null) {
            // No session or previous session ended → CREATE NEW
            VideoCallSession session = VideoCallSession.builder()
                    .appointment(appointment)
                    .patient(appointment.getPatient())
                    .expert(appointment.getExpert())
                    .peerSessionId(UUID.randomUUID().toString())
                    .build();

            // Set enter time for the role that created the session
            if ("patient".equals(role)) {
                session.setPatientEnterTime(LocalDateTime.now());
            } else {
                session.setExpertEnterTime(LocalDateTime.now());
            }

            session = videoCallSessionRepository.save(session);

            // Update appointment status
            if (appointment.getSessionStartedAt() == null) {
                appointment.setSessionStartedAt(LocalDateTime.now());
            }
            appointment.setStatus(AppointmentStatus.IN_PROGRESS);
            appointmentRepository.save(appointment);

            log.info("Created new video call session: {} for appointment: {} by {}",
                    session.getId(), appointmentId, role);
            return toDTO(session);
        }

        // Active session exists → SECOND person joining
        if ("patient".equals(role)) {
            existing.setPatientEnterTime(LocalDateTime.now());
        } else {
            existing.setExpertEnterTime(LocalDateTime.now());
        }
        existing = videoCallSessionRepository.save(existing);

        log.info("Joined existing video call session: {} for appointment: {} by {}",
                existing.getId(), appointmentId, role);
        return toDTO(existing);
    }

    /**
     * End a video call session.
     * Sets endTime and calculates duration.
     */
    @Transactional
    public VideoCallSessionDTO endSession(Long sessionId) {
        VideoCallSession session = videoCallSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (session.getEndTime() != null) {
            log.info("Session {} already ended, ignoring...", sessionId);
            return toDTO(session);
        }

        session.setEndTime(LocalDateTime.now());

        // Calculate duration from the earliest enter time
        LocalDateTime effectiveStart = session.getPatientEnterTime();
        if (effectiveStart == null || (session.getExpertEnterTime() != null
                && session.getExpertEnterTime().isBefore(effectiveStart))) {
            effectiveStart = session.getExpertEnterTime();
        }

        if (effectiveStart != null) {
            Duration duration = Duration.between(effectiveStart, session.getEndTime());
            session.setDurationMinutes((int) duration.toMinutes());
        }

        session = videoCallSessionRepository.save(session);

        Appointment appointment = session.getAppointment();

        // Sum execution time into Appointment cumulative
        int durationSeconds = 0;
        if (effectiveStart != null) {
            durationSeconds = (int) Duration.between(effectiveStart, session.getEndTime()).getSeconds();
        }
        int currentTotalDurationSeconds = appointment.getSessionDurationSeconds() == null ? 0
                : appointment.getSessionDurationSeconds();
        currentTotalDurationSeconds += durationSeconds;
        appointment.setSessionDurationSeconds(currentTotalDurationSeconds);
        appointment.setSessionCompletedAt(LocalDateTime.now());

        // Only mark COMPLETED if the scheduled end time has passed.
        // If time remains, keep IN_PROGRESS so both sides can rejoin.
        if (LocalDateTime.now().isAfter(appointment.getEndTime())) {
            appointment.setStatus(AppointmentStatus.COMPLETED);
        } else {
            appointment.setStatus(AppointmentStatus.IN_PROGRESS);
        }
        appointmentRepository.save(appointment);

        log.info("Ended video call session: {} with duration: {} seconds, total: {} seconds",
                sessionId, durationSeconds, currentTotalDurationSeconds);

        // Deduct session credit if TOTAL duration >= configured minimum and credit NOT YET deducted
        UserRole expertRole = session.getExpert().getUser().getRole();
        int minDurationMinutes = getMinDurationMinutes(expertRole);
        int totalMinutes = currentTotalDurationSeconds / 60;
        if (totalMinutes >= minDurationMinutes && !appointment.getCreditDeducted()) {
            deductSessionCredit(session.getPatient().getId(), expertRole);

            appointment.setCreditDeducted(true);
            appointmentRepository.save(appointment);

            SessionCompletedEvent event = new SessionCompletedEvent(
                    appointment.getId(),
                    session.getPatient().getId(),
                    session.getExpert().getId(),
                    currentTotalDurationSeconds,
                    appointment.getRoomId());
            kafkaTemplate.send("session-completed", event);
            log.info("Published SessionCompletedEvent for session: {}", session.getId());
        }

        return toDTO(session);
    }

    /**
     * Reset a zombie session: delete it and create a new one.
     * Called when a client detects "peer-unavailable" — the other side's
     * session exists in DB but they're not actually connected to PeerJS.
     */
    @Transactional
    public VideoCallSessionDTO resetSession(Long sessionId, Long appointmentId, String role) {
        videoCallSessionRepository.deleteById(sessionId);
        log.info("Deleted zombie session: {} for appointment: {}", sessionId, appointmentId);
        return startSession(appointmentId, role);
    }

    private int getMinDurationMinutes(UserRole role) {
        String key = switch (role) {
            case CLINICAL_PSYCHOLOGIST -> "clinical_psychologist_duration";
            case PSYCHOLOGICAL_COUNSELOR -> "psychological_counselor_duration";
            case DIETITIAN -> "dietitian_duration";
            case PHYSIOTHERAPIST -> "physiotherapist_duration";
            default -> null;
        };
        if (key == null) return 5;
        return systemSettingsRepository.findBySettingKey(key)
                .map(s -> {
                    try { return Integer.parseInt(s.getSettingValue()); }
                    catch (NumberFormatException e) { return 5; }
                })
                .orElse(5);
    }

    protected void deductSessionCredit(Long patientId, UserRole expertRole) {
        UserSessionCredit credit = userSessionCreditRepository.findByPatientId(patientId)
                .orElseThrow(() -> new RuntimeException("No session credits found for patient"));

        switch (expertRole) {
            case CLINICAL_PSYCHOLOGIST:
                if (credit.getClinicalPsychologistSessions() <= 0)
                    throw new RuntimeException("No remaining clinical psychologist sessions");
                credit.setClinicalPsychologistSessions(credit.getClinicalPsychologistSessions() - 1);
                break;
            case PSYCHOLOGICAL_COUNSELOR:
                if (credit.getPsychologicalCounselorSessions() <= 0)
                    throw new RuntimeException("No remaining psychological counselor sessions");
                credit.setPsychologicalCounselorSessions(credit.getPsychologicalCounselorSessions() - 1);
                break;
            case DIETITIAN:
                if (credit.getDietitianSessions() <= 0)
                    throw new RuntimeException("No remaining dietitian sessions");
                credit.setDietitianSessions(credit.getDietitianSessions() - 1);
                break;
            case PHYSIOTHERAPIST:
                if (credit.getPhysiotherapistSessions() <= 0)
                    throw new RuntimeException("No remaining physiotherapist sessions");
                credit.setPhysiotherapistSessions(credit.getPhysiotherapistSessions() - 1);
                break;
            default:
                throw new RuntimeException("Invalid expert role for session credit: " + expertRole);
        }

        credit.setTotalSessionsUsed(credit.getTotalSessionsUsed() + 1);
        credit.setLastUsedAt(LocalDateTime.now());
        userSessionCreditRepository.save(credit);

        log.info("Deducted 1 {} session credit from patient {}. Remaining: {}",
                expertRole, patientId, credit.getRemainingCredits());
    }

    public VideoCallSessionDTO getSessionByAppointmentId(Long appointmentId) {
        VideoCallSession session = videoCallSessionRepository.findFirstByAppointmentIdOrderByIdDesc(appointmentId)
                .orElseThrow(() -> new RuntimeException("Session not found for appointment"));
        return toDTO(session);
    }

    public UserSessionCredit getPatientCredits(Long patientId) {
        return userSessionCreditRepository.findByPatientId(patientId)
                .orElseThrow(() -> new RuntimeException("No session credits found"));
    }

    private VideoCallSessionDTO toDTO(VideoCallSession session) {
        String status = "ACTIVE";
        if (session.getEndTime() != null) {
            status = "COMPLETED";
        }

        return VideoCallSessionDTO.builder()
                .id(session.getId())
                .appointmentId(session.getAppointment().getId())
                .roomId(session.getAppointment().getRoomId())
                .peerSessionId(session.getPeerSessionId())
                .patientId(session.getPatient().getId())
                .patientName(session.getPatient().getUser().getFullName())
                .psychologistId(session.getExpert().getId())
                .psychologistName(session.getExpert().getUser().getFullName())
                .patientEnterTime(session.getPatientEnterTime())
                .expertEnterTime(session.getExpertEnterTime())
                .endTime(session.getEndTime())
                .durationMinutes(session.getDurationMinutes())
                .status(status)
                .build();
    }
}
