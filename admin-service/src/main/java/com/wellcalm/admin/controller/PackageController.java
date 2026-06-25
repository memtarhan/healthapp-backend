package com.wellcalm.admin.controller;

import com.wellcalm.admin.dto.AdminAppointmentDTO;
import com.wellcalm.admin.service.PackageService;
import com.wellcalm.common.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class PackageController {

    private final PackageService packageService;

    @GetMapping("/packages")
    public ResponseEntity<List<SessionPackage>> getAllPackages() {
        return ResponseEntity.ok(packageService.getAllPackages());
    }

    @PostMapping("/packages")
    public ResponseEntity<SessionPackage> createPackage(@RequestBody SessionPackage sessionPackage) {
        return ResponseEntity.ok(packageService.createPackage(sessionPackage));
    }

    @PutMapping("/packages/{id}")
    public ResponseEntity<SessionPackage> updatePackage(
            @PathVariable Long id,
            @RequestBody SessionPackage sessionPackage) {
        return ResponseEntity.ok(packageService.updatePackage(id, sessionPackage));
    }

    @DeleteMapping("/packages/{id}")
    public ResponseEntity<Void> deletePackage(@PathVariable Long id) {
        packageService.deletePackage(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AdminAppointmentDTO>> getAllAppointments() {
        return ResponseEntity.ok(packageService.getAllAppointments());
    }

    @GetMapping("/payments")
    public ResponseEntity<List<PackagePurchase>> getAllPayments() {
        return ResponseEntity.ok(packageService.getAllPayments());
    }

    @GetMapping("/earnings")
    public ResponseEntity<List<ExpertEarning>> getAllEarnings() {
        return ResponseEntity.ok(packageService.getAllEarnings());
    }

    @GetMapping("/earnings/expert/{expertId}")
    public ResponseEntity<List<ExpertEarning>> getEarningsByExpert(@PathVariable Long expertId) {
        return ResponseEntity.ok(packageService.getEarningsByExpert(expertId));
    }
}
