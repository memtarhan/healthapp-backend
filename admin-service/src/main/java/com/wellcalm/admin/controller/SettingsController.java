package com.wellcalm.admin.controller;

import com.wellcalm.admin.service.SettingsService;
import com.wellcalm.common.entity.SystemSettings;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService settingsService;

    @GetMapping("/settings")
    public ResponseEntity<Map<String, String>> getAllSettings() {
        return ResponseEntity.ok(settingsService.getAllSettings());
    }

    @PutMapping("/settings")
    public ResponseEntity<SystemSettings> updateSetting(@RequestBody Map<String, String> request) {
        String key = request.get("key");
        String value = request.get("value");
        return ResponseEntity.ok(settingsService.updateSetting(key, value));
    }
}
