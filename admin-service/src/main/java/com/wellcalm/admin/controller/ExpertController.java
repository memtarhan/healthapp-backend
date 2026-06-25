package com.wellcalm.admin.controller;

import com.wellcalm.admin.service.ExpertService;
import com.wellcalm.common.dto.CreateExpertRequest;
import com.wellcalm.common.dto.PsychologistDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class ExpertController {

    private final ExpertService expertService;

    @GetMapping("/experts")
    public ResponseEntity<List<PsychologistDTO>> getAllPsychologists() {
        return ResponseEntity.ok(expertService.getAllPsychologists());
    }

    @PostMapping("/experts")
    public ResponseEntity<PsychologistDTO> createExpert(@Valid @RequestBody CreateExpertRequest req) {
        PsychologistDTO created = expertService.createExpert(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/experts/{id}")
    public ResponseEntity<PsychologistDTO> getExpertById(@PathVariable Long id) {
        return ResponseEntity.ok(expertService.getExpertById(id));
    }

    @GetMapping("/psychologists")
    public ResponseEntity<List<PsychologistDTO>> getAllPsychologistsAlias() {
        return ResponseEntity.ok(expertService.getAllPsychologists());
    }

    @PutMapping("/experts/{id}")
    public ResponseEntity<PsychologistDTO> updatePsychologist(
            @PathVariable Long id,
            @RequestBody PsychologistDTO dto) {
        return ResponseEntity.ok(expertService.updatePsychologist(id, dto));
    }

    @PutMapping("/psychologists/{id}/approve")
    public ResponseEntity<PsychologistDTO> approvePsychologist(
            @PathVariable Long id,
            @RequestParam boolean approved) {
        return ResponseEntity.ok(expertService.approvePsychologist(id, approved));
    }
}
