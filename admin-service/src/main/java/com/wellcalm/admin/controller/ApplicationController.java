package com.wellcalm.admin.controller;

import com.wellcalm.admin.service.ApplicationService;
import com.wellcalm.common.dto.ExpertApplicationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @GetMapping("/applications")
    public ResponseEntity<List<ExpertApplicationDTO>> getAllApplications() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    @GetMapping("/applications/{id}")
    public ResponseEntity<ExpertApplicationDTO> getApplication(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplication(id));
    }

    @PutMapping("/applications/{id}/approve")
    public ResponseEntity<ExpertApplicationDTO> approveApplication(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        BigDecimal hourlyRate = new BigDecimal(request.get("hourlyRate").toString());
        String adminNotes = (String) request.get("adminNotes");
        Long reviewedBy = request.get("reviewedBy") != null
                ? Long.valueOf(request.get("reviewedBy").toString())
                : null;

        return ResponseEntity.ok(applicationService.approveApplication(id, hourlyRate, adminNotes, reviewedBy));
    }

    @PutMapping("/applications/{id}/reject")
    public ResponseEntity<ExpertApplicationDTO> rejectApplication(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        String adminNotes = (String) request.get("adminNotes");
        Long reviewedBy = request.get("reviewedBy") != null
                ? Long.valueOf(request.get("reviewedBy").toString())
                : null;

        return ResponseEntity.ok(applicationService.rejectApplication(id, adminNotes, reviewedBy));
    }
}
