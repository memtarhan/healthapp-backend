package com.wellcalm.admin.controller;

import com.wellcalm.admin.service.SeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class SeedController {

    private final SeedService seedService;

    @PostMapping("/seed/packages")
    public ResponseEntity<Map<String, Object>> seedPackages() {
        return ResponseEntity.ok(seedService.seedSessionPackages());
    }

    @PostMapping("/seed/experts")
    public ResponseEntity<Map<String, Object>> seedExperts() {
        return ResponseEntity.ok(seedService.seedExperts());
    }

    @PostMapping("/seed/patients")
    public ResponseEntity<Map<String, Object>> seedPatients() {
        return ResponseEntity.ok(seedService.seedPatients());
    }

    @PostMapping("/seed/specializations")
    public ResponseEntity<Map<String, Object>> seedSpecializations() {
        return ResponseEntity.ok(seedService.seedSpecializations());
    }

    @PostMapping("/seed/matching-questions")
    public ResponseEntity<Map<String, Object>> seedMatchingQuestions() {
        return ResponseEntity.ok(seedService.seedMatchingQuestions());
    }

    @PostMapping("/seed/all")
    public ResponseEntity<Map<String, Object>> seedAll() {
        return ResponseEntity.ok(seedService.seedAll());
    }
}
