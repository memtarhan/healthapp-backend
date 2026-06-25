package com.wellcalm.core.controller;

import com.wellcalm.common.dto.AvailabilityDTO;
import com.wellcalm.common.dto.ExpertDTO;
import com.wellcalm.core.service.ExpertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for expert endpoints
 * Serves data in a format compatible with the frontend
 */
@Slf4j
@RestController
@RequestMapping("/api/experts")
@RequiredArgsConstructor
public class ExpertController {

    private final ExpertService expertService;

    /**
     * Get all approved experts
     * Supports optional filtering by specialty
     */
    @GetMapping
    public ResponseEntity<List<ExpertDTO>> getAllExperts(
            @RequestParam(required = false) String specialty) {
        log.info("Get all experts request, specialty filter: {}", specialty);
        List<ExpertDTO> experts = specialty != null
            ? expertService.getExpertsBySpecialty(specialty)
            : expertService.getAllApprovedExperts();
        return ResponseEntity.ok(experts);
    }

    /**
     * Get expert by ID
     */
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<ExpertDTO> getExpertById(@PathVariable Long id) {
        log.info("Get expert by ID: {}", id);
        return ResponseEntity.ok(expertService.getExpertById(id));
    }

    /**
     * Get expert availability slots
     */
    @GetMapping("/{id:\\d+}/availability")
    public ResponseEntity<List<AvailabilityDTO>> getExpertAvailability(@PathVariable Long id) {
        log.info("Get availability for expert ID: {}", id);
        return ResponseEntity.ok(expertService.getExpertAvailability(id));
    }
}
