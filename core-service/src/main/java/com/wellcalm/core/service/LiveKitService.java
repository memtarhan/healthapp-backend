package com.wellcalm.core.service;

import com.wellcalm.core.dto.LiveKitSessionDTO;
import com.wellcalm.common.entity.Appointment;
import com.wellcalm.common.entity.VideoCallSession;
import com.wellcalm.core.repository.AppointmentRepository;
import com.wellcalm.core.repository.VideoCallSessionRepository;
import io.livekit.server.AccessToken;
import io.livekit.server.RoomJoin;
import io.livekit.server.RoomName;
import io.livekit.server.WebhookReceiver;
import livekit.LivekitWebhook.WebhookEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LiveKitService {

    private final VideoCallSessionRepository videoCallSessionRepository;
    private final AppointmentRepository appointmentRepository;
    private final VideoCallService videoCallService; // To reuse existing billing logic[cite: 23]

    @Value("${livekit.api.key}")
    private String liveKitApiKey;

    @Value("${livekit.api.secret}")
    private String liveKitApiSecret;

    @Value("${livekit.server.url}")
    private String liveKitServerUrl;

    @Transactional
    public LiveKitSessionDTO startLiveKitSession(Long appointmentId, String role) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (LocalDateTime.now().isAfter(appointment.getEndTime())) {
            throw new RuntimeException("Appointment time is over");
        }

        String roomId = appointment.getRoomId();

        // 1. Create or update session using the existing pessimistic lock logic
        VideoCallSession session = videoCallSessionRepository
                .findByAppointmentIdForUpdate(appointmentId)
                .orElse(null);

        if (session == null || session.getEndTime() != null) {
            session = VideoCallSession.builder()
                    .appointment(appointment)
                    .patient(appointment.getPatient())
                    .expert(appointment.getExpert())
                    .peerSessionId(UUID.randomUUID().toString()) // Keep for DB constraints, though unused by LiveKit
                    .build();
        }

        if ("patient".equals(role)) {
            session.setPatientEnterTime(LocalDateTime.now());
        } else {
            session.setExpertEnterTime(LocalDateTime.now());
        }

        session = videoCallSessionRepository.save(session);

        // 2. Generate LiveKit JWT
        AccessToken token = new AccessToken(liveKitApiKey, liveKitApiSecret);

        // Identity: Format as role_userId
        String identity = role + "_" + (role.equals("patient") ?
                session.getPatient().getId() : session.getExpert().getId());

        token.setName(identity);
        token.setIdentity(identity);
        token.addGrants(new RoomJoin(true), new RoomName(roomId));

        // Set TTL to 2 hours to cover max appointment duration safely[cite: 20]
        token.setTtl(7200);

        return LiveKitSessionDTO.builder()
                .id(session.getId())
                .appointmentId(appointment.getId())
                .roomId(roomId)
                .liveKitToken(token.toJwt())
                .liveKitServerUrl(liveKitServerUrl)
                .status("ACTIVE")
                .build();
    }

    @Transactional
    public void handleLiveKitWebhook(String authHeader, String body) {
        try {
            // Validate signature securely[cite: 20]
            WebhookReceiver webhookReceiver = new WebhookReceiver(liveKitApiKey, liveKitApiSecret);
            WebhookEvent event = webhookReceiver.receive(body, authHeader);

            log.info("Received LiveKit webhook event: {}", event.getEvent());

            if ("room.finished".equals(event.getEvent())) {
                String roomId = event.getRoom().getName();

                // Find appointment by roomId
                Appointment appointment = appointmentRepository.findByRoomId(roomId)
                        .orElseThrow(() -> new RuntimeException("Appointment not found for room: " + roomId));

                // Find the active session and reuse the existing endSession logic
                VideoCallSession session = videoCallSessionRepository
                        .findFirstByAppointmentIdOrderByIdDesc(appointment.getId())
                        .orElse(null);

                if (session != null && session.getEndTime() == null) {
                    log.info("LiveKit room finished, triggering billing and cleanup for session: {}", session.getId());
                    videoCallService.endSession(session.getId()); // Reuses existing billing/Kafka logic[cite: 23]
                }
            }
        } catch (Exception e) {
            log.error("Failed to process LiveKit webhook", e);
            throw new RuntimeException("Webhook processing failed");
        }
    }
}