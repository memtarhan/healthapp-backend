package com.wellcalm.core.controller;

import com.wellcalm.core.service.LiveKitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks/livekit")
@RequiredArgsConstructor
public class LiveKitWebhookController {

    private final LiveKitService liveKitService;

    // Must be publicly accessible (disable in Spring Security Config for this path)[cite: 20]
    @PostMapping
    public ResponseEntity<Void> receiveWebhook(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody String body) {
        liveKitService.handleLiveKitWebhook(authHeader, body);
        return ResponseEntity.ok().build();
    }
}