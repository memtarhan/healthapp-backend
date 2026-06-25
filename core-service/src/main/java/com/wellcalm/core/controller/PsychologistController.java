package com.wellcalm.core.controller;

import com.wellcalm.common.dto.AppointmentDTO;
import com.wellcalm.common.dto.PsychologistDTO;
import com.wellcalm.common.entity.Expert;
import com.wellcalm.common.entity.Patient;
import com.wellcalm.common.entity.PatientAssignedExpert;
import com.wellcalm.common.security.JwtAuthenticationFilter;
import com.wellcalm.core.service.AppointmentService;
import com.wellcalm.core.service.PatientService;
import com.wellcalm.core.service.PsychologistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/psychologists")
@RequiredArgsConstructor
public class PsychologistController {

    private final PsychologistService psychologistService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    @GetMapping
    public ResponseEntity<List<PsychologistDTO>> getAllApprovedPsychologists() {
        return ResponseEntity.ok(psychologistService.getAllApprovedPsychologists());
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<PsychologistDTO> getPsychologist(@PathVariable Long id) {
        return ResponseEntity.ok(psychologistService.getPsychologistById(id));
    }

    /**
     * Get patients assigned to the currently authenticated expert
     */
    @GetMapping("/patients")
    public ResponseEntity<Map<String, Object>> getMyPatients() {
        try {
            JwtAuthenticationFilter.UserDetailsImpl principal =
                    (JwtAuthenticationFilter.UserDetailsImpl) SecurityContextHolder
                            .getContext().getAuthentication().getPrincipal();
            Long userId = principal.getId();

            Expert expert = patientService.getExpertByUserId(userId);
            List<PatientAssignedExpert> assignments = patientService.getPatientsByExpertId(expert.getId());

            List<Map<String, Object>> patientList = assignments.stream().map(assignment -> {
                Patient patient = assignment.getPatient();
                Map<String, Object> p = new HashMap<>();
                p.put("id", String.valueOf(patient.getId()));
                p.put("name", patient.getUser().getFullName());
                p.put("email", patient.getUser().getEmail());
                p.put("phone", patient.getUser().getPhone() != null ? patient.getUser().getPhone() : "");
                p.put("avatar", "https://api.dicebear.com/7.x/avataaars/svg?seed=" + patient.getId());
                p.put("birthDate", patient.getBirthDate() != null ? patient.getBirthDate().toString() : null);
                p.put("startDate", assignment.getAssignedAt() != null
                        ? assignment.getAssignedAt().format(DateTimeFormatter.ISO_LOCAL_DATE) : null);
                p.put("totalSessions", 0);
                p.put("lastSession", (Object) null);
                p.put("diagnosis", (Object) null);
                p.put("status", "active");
                p.put("notes", Collections.emptyList());
                return p;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(Map.of("patients", patientList));
        } catch (Exception e) {
            log.error("Error getting patients for expert: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("patients", Collections.emptyList(), "error", e.getMessage()));
        }
    }

    /**
     * Get a specific patient's details (must be assigned to the authenticated expert)
     */
    @GetMapping("/patients/{patientId}")
    public ResponseEntity<?> getPatientDetail(@PathVariable Long patientId) {
        try {
            JwtAuthenticationFilter.UserDetailsImpl principal =
                    (JwtAuthenticationFilter.UserDetailsImpl) SecurityContextHolder
                            .getContext().getAuthentication().getPrincipal();
            Long userId = principal.getId();

            Expert expert = patientService.getExpertByUserId(userId);
            List<PatientAssignedExpert> assignments = patientService.getPatientsByExpertId(expert.getId());

            PatientAssignedExpert assignment = assignments.stream()
                    .filter(a -> a.getPatient().getId().equals(patientId))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Patient not assigned to this expert"));

            Patient patient = assignment.getPatient();
            Map<String, Object> p = new HashMap<>();
            p.put("id", String.valueOf(patient.getId()));
            p.put("name", patient.getUser().getFullName());
            p.put("email", patient.getUser().getEmail());
            p.put("phone", patient.getUser().getPhone() != null ? patient.getUser().getPhone() : "");
            p.put("avatar", "https://api.dicebear.com/7.x/avataaars/svg?seed=" + patient.getId());
            p.put("birthDate", patient.getBirthDate() != null ? patient.getBirthDate().toString() : null);
            p.put("startDate", assignment.getAssignedAt() != null
                    ? assignment.getAssignedAt().format(DateTimeFormatter.ISO_LOCAL_DATE) : null);
            p.put("totalSessions", 0);
            p.put("lastSession", (Object) null);
            p.put("diagnosis", (Object) null);
            p.put("status", "active");
            p.put("notes", Collections.emptyList());

            return ResponseEntity.ok(p);
        } catch (Exception e) {
            log.error("Error getting patient detail: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get appointments for a specific patient with the authenticated expert
     */
    @GetMapping("/patients/{patientId}/appointments")
    public ResponseEntity<Map<String, Object>> getPatientAppointments(@PathVariable Long patientId) {
        try {
            JwtAuthenticationFilter.UserDetailsImpl principal =
                    (JwtAuthenticationFilter.UserDetailsImpl) SecurityContextHolder
                            .getContext().getAuthentication().getPrincipal();
            Long userId = principal.getId();

            Expert expert = patientService.getExpertByUserId(userId);
            List<AppointmentDTO> allAppointments = appointmentService.getPsychologistAppointments(expert.getId());

            // Filter to only this patient's appointments
            List<Map<String, Object>> patientAppointments = allAppointments.stream()
                    .filter(a -> a.getPatientId().equals(patientId))
                    .map(a -> {
                        Map<String, Object> apt = new HashMap<>();
                        apt.put("id", String.valueOf(a.getId()));
                        apt.put("patientId", String.valueOf(a.getPatientId()));
                        apt.put("patientName", a.getPatientName());
                        apt.put("date", a.getStartTime().toLocalDate().toString());
                        apt.put("time", a.getStartTime().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
                        apt.put("duration", 60);
                        apt.put("type", "session");
                        apt.put("status", a.getStatus().name().toLowerCase());
                        apt.put("notes", a.getNotes() != null ? a.getNotes() : "");
                        return apt;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of("appointments", patientAppointments));
        } catch (Exception e) {
            log.error("Error getting patient appointments: {}", e.getMessage());
            return ResponseEntity.ok(Map.of("appointments", Collections.emptyList()));
        }
    }

    @GetMapping("/profile/me")
    public ResponseEntity<PsychologistDTO> getMyProfile() {
        try {
            JwtAuthenticationFilter.UserDetailsImpl principal =
                    (JwtAuthenticationFilter.UserDetailsImpl) SecurityContextHolder
                            .getContext().getAuthentication().getPrincipal();
            Long userId = principal.getId();

            return ResponseEntity.ok(psychologistService.getPsychologistProfileByUserId(userId));
        } catch (Exception e) {
            log.error("Error fetching expert profile: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
}
