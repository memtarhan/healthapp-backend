package com.wellcalm.core.controller;

import com.wellcalm.common.dto.SessionPackageDTO;
import com.wellcalm.common.entity.UserRole;
import com.wellcalm.core.service.SessionPackageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/packages")
@RequiredArgsConstructor
public class SessionPackageController {

    private final SessionPackageService sessionPackageService;

    @GetMapping
    public ResponseEntity<List<SessionPackageDTO>> getAllActivePackages(
            @RequestParam(required = false) UserRole expertType) {
        if (expertType != null) {
            return ResponseEntity.ok(sessionPackageService.getPackagesByExpertType(expertType));
        }
        return ResponseEntity.ok(sessionPackageService.getAllActivePackages());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionPackageDTO> getPackage(@PathVariable Long id) {
        return ResponseEntity.ok(sessionPackageService.getPackageById(id));
    }

    @PostMapping
    public ResponseEntity<SessionPackageDTO> createPackage(@RequestBody SessionPackageDTO dto) {
        return ResponseEntity.ok(sessionPackageService.createPackage(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SessionPackageDTO> updatePackage(
            @PathVariable Long id,
            @RequestBody SessionPackageDTO dto) {
        return ResponseEntity.ok(sessionPackageService.updatePackage(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePackage(@PathVariable Long id) {
        sessionPackageService.deletePackage(id);
        return ResponseEntity.noContent().build();
    }
}
