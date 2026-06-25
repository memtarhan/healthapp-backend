package com.wellcalm.admin.controller;

import com.wellcalm.admin.service.UserService;
import com.wellcalm.common.dto.CreateAdminRequest;
import com.wellcalm.common.entity.Appointment;
import com.wellcalm.common.entity.User;
import com.wellcalm.common.entity.UserRole;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(userService.getDashboardStats());
    }

    @GetMapping("/dashboard/recent-activities")
    public ResponseEntity<List<Map<String, Object>>> getRecentActivities() {
        return ResponseEntity.ok(userService.getRecentActivities());
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/users/{id}/sessions")
    public ResponseEntity<Map<String, Integer>> getUserSessionCredits(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserSessionCredits(id));
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<User> updateUserRole(
            @PathVariable Long id,
            @RequestParam UserRole role) {
        return ResponseEntity.ok(userService.updateUserRole(id, role));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{id}/sessions")
    public ResponseEntity<Map<String, Object>> addUserSession(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        String roleStr = (String) request.get("role");
        Integer sessionCount = (Integer) request.get("sessionCount");

        if (roleStr == null || sessionCount == null) {
            return ResponseEntity.badRequest().build();
        }

        UserRole role = UserRole.valueOf(roleStr);
        var credit = userService.addUserSession(id, role, sessionCount);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Sessions added successfully");
        response.put("clinicalPsychologistSessions", credit.getClinicalPsychologistSessions());
        response.put("psychologicalCounselorSessions", credit.getPsychologicalCounselorSessions());
        response.put("dietitianSessions", credit.getDietitianSessions());
        response.put("physiotherapistSessions", credit.getPhysiotherapistSessions());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/users/{id}/sessions")
    public ResponseEntity<Map<String, Object>> removeUserSession(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        String roleStr = (String) request.get("role");
        Integer sessionCount = (Integer) request.get("sessionCount");

        if (roleStr == null || sessionCount == null) {
            return ResponseEntity.badRequest().build();
        }

        UserRole role = UserRole.valueOf(roleStr);
        var credit = userService.removeUserSession(id, role, sessionCount);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Sessions removed successfully");
        response.put("clinicalPsychologistSessions", credit.getClinicalPsychologistSessions());
        response.put("psychologicalCounselorSessions", credit.getPsychologicalCounselorSessions());
        response.put("dietitianSessions", credit.getDietitianSessions());
        response.put("physiotherapistSessions", credit.getPhysiotherapistSessions());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/admins")
    public ResponseEntity<List<User>> getAdmins() {
        return ResponseEntity.ok(userService.getAdmins());
    }

    @PostMapping("/users/admins")
    public ResponseEntity<User> createAdmin(@Valid @RequestBody CreateAdminRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createAdmin(req));
    }

    @GetMapping("/users/{id}/appointments")
    public ResponseEntity<List<Appointment>> getUserAppointments(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserAppointments(id));
    }
}
