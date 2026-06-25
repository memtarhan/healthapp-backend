package com.wellcalm.core.controller;

import com.wellcalm.common.dto.VideoCallSessionDTO;
import com.wellcalm.common.entity.UserSessionCredit;
import com.wellcalm.core.service.VideoCallService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/video-call")
@RequiredArgsConstructor
public class VideoCallController {

    private final VideoCallService videoCallService;

    @PostMapping("/start/{appointmentId}")
    public ResponseEntity<VideoCallSessionDTO> startSession(
            @PathVariable Long appointmentId,
            @RequestParam(defaultValue = "patient") String role) {
        return ResponseEntity.ok(videoCallService.startSession(appointmentId, role));
    }

    @PostMapping("/end/{sessionId}")
    public ResponseEntity<VideoCallSessionDTO> endSession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(videoCallService.endSession(sessionId));
    }

    /**
     * Reset a zombie session and create a new one.
     * Called when the client detects peer-unavailable (other side not on PeerJS).
     */
    @PostMapping("/reset/{sessionId}")
    public ResponseEntity<VideoCallSessionDTO> resetSession(
            @PathVariable Long sessionId,
            @RequestParam Long appointmentId,
            @RequestParam(defaultValue = "patient") String role) {
        return ResponseEntity.ok(videoCallService.resetSession(sessionId, appointmentId, role));
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<VideoCallSessionDTO> getSessionByAppointment(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(videoCallService.getSessionByAppointmentId(appointmentId));
    }

    @GetMapping("/credits/{patientId}")
    public ResponseEntity<UserSessionCredit> getPatientCredits(@PathVariable Long patientId) {
        return ResponseEntity.ok(videoCallService.getPatientCredits(patientId));
    }
}
