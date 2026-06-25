package com.wellcalm.core.controller;



import com.wellcalm.core.dto.LiveKitSessionDTO;
import com.wellcalm.core.service.LiveKitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/video-call/livekit")
@RequiredArgsConstructor
public class LiveKitController {

    private final LiveKitService liveKitService;

    @PostMapping("/start/{appointmentId}")
    public ResponseEntity<LiveKitSessionDTO> startLiveKitSession(
            @PathVariable Long appointmentId,
            @RequestParam(defaultValue = "patient") String role) {
        return ResponseEntity.ok(liveKitService.startLiveKitSession(appointmentId, role));
    }
}