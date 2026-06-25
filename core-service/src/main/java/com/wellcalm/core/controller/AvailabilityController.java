package com.wellcalm.core.controller;

import com.wellcalm.common.dto.AvailabilityDTO;
import com.wellcalm.common.dto.TimeSlotDTO;
import com.wellcalm.common.entity.Expert;
import com.wellcalm.common.security.JwtAuthenticationFilter;
import com.wellcalm.core.service.AvailabilityService;
import com.wellcalm.core.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService availabilityService;
    private final PatientService patientService;

    /**
     * Get current expert's weekly schedule
     */
    @GetMapping("/my-schedule")
    public ResponseEntity<Map<String, Object>> getMySchedule() {
        JwtAuthenticationFilter.UserDetailsImpl principal =
                (JwtAuthenticationFilter.UserDetailsImpl) SecurityContextHolder
                        .getContext().getAuthentication().getPrincipal();
        Expert expert = patientService.getExpertByUserId(principal.getId());
        return ResponseEntity.ok(availabilityService.getWeeklySchedule(expert.getId()));
    }

    /**
     * Save current expert's weekly schedule (bulk save)
     */
    @PutMapping("/my-schedule")
    public ResponseEntity<Map<String, Object>> saveMySchedule(
            @RequestBody Map<String, Map<String, Object>> schedule) {
        JwtAuthenticationFilter.UserDetailsImpl principal =
                (JwtAuthenticationFilter.UserDetailsImpl) SecurityContextHolder
                        .getContext().getAuthentication().getPrincipal();
        Expert expert = patientService.getExpertByUserId(principal.getId());
        return ResponseEntity.ok(availabilityService.saveWeeklySchedule(expert.getId(), schedule));
    }

    @GetMapping("/expert/{expertId}")
    public ResponseEntity<List<AvailabilityDTO>> getExpertAvailability(@PathVariable Long expertId) {
        return ResponseEntity.ok(availabilityService.getExpertAvailability(expertId));
    }

    @PostMapping
    public ResponseEntity<AvailabilityDTO> createAvailability(@RequestBody AvailabilityDTO dto) {
        return ResponseEntity.ok(availabilityService.createAvailability(dto.getPsychologistId(), dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AvailabilityDTO> updateAvailability(
            @PathVariable Long id,
            @RequestBody AvailabilityDTO dto) {
        return ResponseEntity.ok(availabilityService.updateAvailability(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAvailability(@PathVariable Long id) {
        availabilityService.deleteAvailability(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/expert/{expertId}/slots")
    public ResponseEntity<List<TimeSlotDTO>> getAvailableSlots(
            @PathVariable Long expertId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(availabilityService.getAvailableSlots(expertId, date));
    }
}
