package com.wellcalm.core.controller;

import com.wellcalm.common.entity.UserRole;
import com.wellcalm.common.entity.Expert;
import com.wellcalm.common.entity.UserSessionCredit;
import com.wellcalm.core.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import com.wellcalm.common.entity.Patient;
import com.wellcalm.common.security.JwtAuthenticationFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    /**
     * Get patient credits/session count
     */
    @GetMapping("/{patientId}/credits")
    public ResponseEntity<Map<String, Object>> getCredits(@PathVariable Long patientId) {
        try {
            UserSessionCredit credit = patientService.getCredits(patientId);

            Map<String, Object> response = new HashMap<>();
            response.put("patientId", patientId);
            response.put("clinicalPsychologistSessions", credit.getClinicalPsychologistSessions());
            response.put("psychologicalCounselorSessions", credit.getPsychologicalCounselorSessions());
            response.put("dietitianSessions", credit.getDietitianSessions());
            response.put("physiotherapistSessions", credit.getPhysiotherapistSessions());
            response.put("totalSessionsPurchased", credit.getTotalSessionsPurchased());
            response.put("totalSessionsUsed", credit.getTotalSessionsUsed());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting credits for patient {}: {}", patientId, e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("patientId", patientId);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.ok(errorResponse);
        }
    }

    /**
     * Add credits to patient account (skip payment for now)
     */
    @PostMapping("/credits/add")
    public ResponseEntity<Map<String, Object>> addCredits(
            @RequestBody AddCreditsRequest request) {
        try {
            // Get current authenticated user
            JwtAuthenticationFilter.UserDetailsImpl principal = (JwtAuthenticationFilter.UserDetailsImpl) SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            Long userId = principal.getId();

            // Get patient by user id
            Patient patient = patientService.getPatientByUserId(userId);
            Long patientId = patient.getId();

            log.info("Adding {} sessions for patient {} (user: {}, type: {})",
                    request.getSessions(), patientId, userId, request.getExpertType());

            UserSessionCredit credit = patientService.addCredits(
                    patientId,
                    request.getSessions(),
                    request.getExpertType());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("patientId", patientId);
            response.put("sessionsAdded", request.getSessions());
            response.put("newBalance", credit.getRemainingCredits());
            response.put("clinicalPsychologistSessions", credit.getClinicalPsychologistSessions());
            response.put("psychologicalCounselorSessions", credit.getPsychologicalCounselorSessions());
            response.put("dietitianSessions", credit.getDietitianSessions());
            response.put("physiotherapistSessions", credit.getPhysiotherapistSessions());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error adding credits: {}", e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Use a session credit (called after session completion)
     */
    @PostMapping("/{patientId}/credits/use")
    public ResponseEntity<Map<String, Object>> useCredit(
            @PathVariable Long patientId,
            @RequestBody UseCreditsRequest request) {
        try {
            boolean success = patientService.useCredit(patientId, request.getExpertType());

            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("patientId", patientId);

            if (success) {
                UserSessionCredit credit = patientService.getCredits(patientId);
                response.put("remainingBalance", credit.getRemainingCredits());
            } else {
                response.put("error", "No available sessions");
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error using credit for patient {}: {}", patientId, e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Get assigned expert for a specific role
     */
    @GetMapping("/{patientId}/experts/assigned")
    public ResponseEntity<Map<String, Object>> getAssignedExpert(
            @PathVariable Long patientId,
            @RequestParam String role) {
        try {
            UserRole expertRole = UserRole.valueOf(role);
            Optional<Expert> expert = patientService.getAssignedExpert(patientId, expertRole);

            Map<String, Object> response = new HashMap<>();
            if (expert.isPresent()) {
                Expert e = expert.get();
                boolean isActive = Boolean.TRUE.equals(e.getActive()) && Boolean.TRUE.equals(e.getApproved());
                response.put("assigned", true);
                response.put("active", isActive);
                response.put("expert", Map.of(
                        "id", e.getId(),
                        "name", e.getUser().getFullName(),
                        "title", e.getUser().getRole() != null ? e.getUser().getRole().name() : "",
                        "avatar", "https://api.dicebear.com/7.x/avataaars/svg?seed=" + e.getId()
                ));
            } else {
                response.put("assigned", false);
                response.put("active", false);
            }
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid role"));
        } catch (Exception e) {
            log.error("Error getting assigned expert for patient {}: {}", patientId, e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Assign expert to patient
     */
    @PostMapping("/experts/assign")
    public ResponseEntity<Map<String, Object>> assignExpert(@RequestBody AssignExpertRequest request) {
        try {
            // Get current authenticated user
            JwtAuthenticationFilter.UserDetailsImpl principal = (JwtAuthenticationFilter.UserDetailsImpl) SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            Long userId = principal.getId();

            // Get patient by user id
            Patient patient = patientService.getPatientByUserId(userId);

            patientService.assignExpert(patient.getId(), request.getExpertId());

            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            log.error("Error assigning expert: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    // Request DTOs
    public static class AssignExpertRequest {
        private Long expertId;

        public Long getExpertId() {
            return expertId;
        }

        public void setExpertId(Long expertId) {
            this.expertId = expertId;
        }
    }

    public static class AddCreditsRequest {
        private int sessions;
        private String packageId;
        private String expertType;

        public int getSessions() {
            return sessions;
        }

        public void setSessions(int sessions) {
            this.sessions = sessions;
        }

        public String getPackageId() {
            return packageId;
        }

        public void setPackageId(String packageId) {
            this.packageId = packageId;
        }

        public String getExpertType() {
            return expertType;
        }

        public void setExpertType(String expertType) {
            this.expertType = expertType;
        }
    }

    public static class UseCreditsRequest {
        private String expertType;

        public String getExpertType() {
            return expertType;
        }

        public void setExpertType(String expertType) {
            this.expertType = expertType;
        }
    }

    /**
     * Get the authenticated patient's profile details
     */
    @GetMapping("/profile/me")
    public ResponseEntity<Map<String, Object>> getMyProfile() {
        try {
            // 1. Get the current user from the JWT Token
            JwtAuthenticationFilter.UserDetailsImpl principal = (JwtAuthenticationFilter.UserDetailsImpl) SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            Long userId = principal.getId();

            // 2. Fetch the patient record associated with this user
            Patient patient = patientService.getPatientByUserId(userId);

            // 3. Map to a clean JSON response
            Map<String, Object> profile = new HashMap<>();
            profile.put("id", patient.getId());
            profile.put("userId", patient.getUser().getId());
            profile.put("fullName", patient.getUser().getFullName());
            profile.put("email", patient.getUser().getEmail());
            profile.put("phone", patient.getUser().getPhone() != null ? patient.getUser().getPhone() : "");
            profile.put("role", patient.getUser().getRole().name());
            profile.put("birthDate", patient.getBirthDate() != null ? patient.getBirthDate().toString() : null);
            profile.put("avatar", "https://api.dicebear.com/7.x/avataaars/svg?seed=" + patient.getId());

            return ResponseEntity.ok(profile);

        } catch (Exception e) {
            log.error("Error fetching patient profile: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
