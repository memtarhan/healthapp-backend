package com.wellcalm.admin.service;

import com.wellcalm.admin.repository.*;
import com.wellcalm.common.dto.CreateAdminRequest;
import com.wellcalm.common.entity.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final UserSessionCreditRepository userSessionCreditRepository;
    private final AppointmentRepository appointmentRepository;
    private final ExpertApplicationRepository expertApplicationRepository;
    private final PackagePurchaseRepository packagePurchaseRepository;
    private final PasswordEncoder passwordEncoder;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public Map<String, Integer> getUserSessionCredits(Long userId) {
        UserSessionCredit credit = userSessionCreditRepository.findByUserId(userId)
                .orElseGet(() -> {
                    UserSessionCredit empty = new UserSessionCredit();
                    empty.setClinicalPsychologistSessions(0);
                    empty.setPsychologicalCounselorSessions(0);
                    empty.setDietitianSessions(0);
                    empty.setPhysiotherapistSessions(0);
                    return empty;
                });

        Map<String, Integer> sessions = new HashMap<>();
        sessions.put("CLINICAL_PSYCHOLOGIST", credit.getClinicalPsychologistSessions());
        sessions.put("PSYCHOLOGICAL_COUNSELOR", credit.getPsychologicalCounselorSessions());
        sessions.put("DIETITIAN", credit.getDietitianSessions());
        sessions.put("PHYSIOTHERAPIST", credit.getPhysiotherapistSessions());

        return sessions;
    }

    @Transactional
    public User updateUserRole(Long userId, UserRole newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRole(newRole);
        userRepository.save(user);

        log.info("Updated user {} role to: {}", userId, newRole);

        return user;
    }

    @Transactional
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
        log.info("Deleted user: {}", userId);
    }

    @Transactional
    public UserSessionCredit addUserSession(Long userId, UserRole role, int sessionCount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserSessionCredit credit = userSessionCreditRepository.findByUserId(userId)
                .orElseGet(() -> {
                    UserSessionCredit newCredit = new UserSessionCredit();
                    newCredit.setUser(user);
                    newCredit.setClinicalPsychologistSessions(0);
                    newCredit.setPsychologicalCounselorSessions(0);
                    newCredit.setDietitianSessions(0);
                    newCredit.setPhysiotherapistSessions(0);
                    newCredit.setTotalSessionsPurchased(0);
                    newCredit.setTotalSessionsUsed(0);

                    // Link Patient if exists
                    patientRepository.findByUserId(userId).ifPresent(newCredit::setPatient);

                    return newCredit;
                });

        // Ensure Patient is linked if missing (for existing records)
        if (credit.getPatient() == null) {
            patientRepository.findByUserId(userId).ifPresent(credit::setPatient);
        }

        switch (role) {
            case CLINICAL_PSYCHOLOGIST:
                credit.setClinicalPsychologistSessions(
                        credit.getClinicalPsychologistSessions() + sessionCount);
                break;
            case PSYCHOLOGICAL_COUNSELOR:
                credit.setPsychologicalCounselorSessions(
                        credit.getPsychologicalCounselorSessions() + sessionCount);
                break;
            case DIETITIAN:
                credit.setDietitianSessions(
                        credit.getDietitianSessions() + sessionCount);
                break;
            case PHYSIOTHERAPIST:
                credit.setPhysiotherapistSessions(
                        credit.getPhysiotherapistSessions() + sessionCount);
                break;
            default:
                throw new RuntimeException("Invalid role for session credit: " + role);
        }

        credit.setTotalSessionsPurchased(credit.getTotalSessionsPurchased() + sessionCount);
        credit.setLastPurchaseAt(LocalDateTime.now());
        credit.setUpdatedAt(LocalDateTime.now());

        userSessionCreditRepository.save(credit);

        log.info("Added {} sessions for role {} to user {}", sessionCount, role, userId);

        return credit;
    }

    @Transactional
    public UserSessionCredit removeUserSession(Long userId, UserRole role, int sessionCount) {
        UserSessionCredit credit = userSessionCreditRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("No session credits found for user " + userId));

        switch (role) {
            case CLINICAL_PSYCHOLOGIST:
                credit.setClinicalPsychologistSessions(
                        Math.max(0, credit.getClinicalPsychologistSessions() - sessionCount));
                break;
            case PSYCHOLOGICAL_COUNSELOR:
                credit.setPsychologicalCounselorSessions(
                        Math.max(0, credit.getPsychologicalCounselorSessions() - sessionCount));
                break;
            case DIETITIAN:
                credit.setDietitianSessions(
                        Math.max(0, credit.getDietitianSessions() - sessionCount));
                break;
            case PHYSIOTHERAPIST:
                credit.setPhysiotherapistSessions(
                        Math.max(0, credit.getPhysiotherapistSessions() - sessionCount));
                break;
            default:
                throw new RuntimeException("Invalid role for session credit: " + role);
        }

        credit.setUpdatedAt(LocalDateTime.now());
        userSessionCreditRepository.save(credit);

        log.info("Removed {} sessions for role {} from user {}", sessionCount, role, userId);

        return credit;
    }

    public List<User> getAdmins() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().isAdminRole())
                .collect(Collectors.toList());
    }

    @Transactional
    public User createAdmin(CreateAdminRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use");
        }
        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName());
        user.setPhone(req.getPhone());
        user.setRole(UserRole.ADMIN);
        log.info("Created admin user: {}", req.getEmail());
        return userRepository.save(user);
    }

    public List<Appointment> getUserAppointments(Long userId) {
        return appointmentRepository.findByPatientUserId(userId);
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalUsers", userRepository.count());
        stats.put("totalPatients", userRepository.countByRole(UserRole.PATIENT));
        stats.put("totalClinicalPsychologists", userRepository.countByRole(UserRole.CLINICAL_PSYCHOLOGIST));
        stats.put("totalPsychologicalCounselors", userRepository.countByRole(UserRole.PSYCHOLOGICAL_COUNSELOR));
        stats.put("totalPhysiotherapists", userRepository.countByRole(UserRole.PHYSIOTHERAPIST));
        stats.put("totalDietitians", userRepository.countByRole(UserRole.DIETITIAN));
        stats.put("totalPsychologists", userRepository.countByRole(UserRole.PSYCHOLOGIST));
        stats.put("totalAppointments", appointmentRepository.count());
        stats.put("pendingApplications", expertApplicationRepository.findByStatus(ApplicationStatus.PENDING).size());

        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime startOfNextMonth = startOfMonth.plusMonths(1);
        BigDecimal monthlyRevenue = packagePurchaseRepository.sumAmountByStatusAndDateRange(
                PackagePurchase.PurchaseStatus.COMPLETED, startOfMonth, startOfNextMonth);
        stats.put("monthlyRevenue", monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO);

        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime startOfNextDay = startOfDay.plusDays(1);
        stats.put("todayAppointments", appointmentRepository.countByStartTimeBetween(startOfDay, startOfNextDay));

        log.info("Dashboard stats retrieved");

        return stats;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getRecentActivities() {
        List<Map<String, Object>> activities = new ArrayList<>();

        userRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .filter(u -> u.getRole() == UserRole.PATIENT)
                .limit(3)
                .forEach(u -> {
                    Map<String, Object> a = new HashMap<>();
                    a.put("type", "USER_REGISTERED");
                    a.put("name", u.getFullName());
                    a.put("timestamp", u.getCreatedAt() != null ? u.getCreatedAt().toString() : null);
                    activities.add(a);
                });

        expertApplicationRepository.findAllByOrderByCreatedAtDesc().stream()
                .limit(3)
                .forEach(app -> {
                    Map<String, Object> a = new HashMap<>();
                    a.put("type", "EXPERT_PENDING");
                    a.put("name", app.getFullName());
                    a.put("role", app.getRole().name());
                    a.put("status", app.getStatus().name());
                    a.put("timestamp", app.getCreatedAt() != null ? app.getCreatedAt().toString() : null);
                    activities.add(a);
                });

        packagePurchaseRepository.findTop5ByStatusOrderByPurchasedAtDesc(PackagePurchase.PurchaseStatus.COMPLETED)
                .forEach(p -> {
                    Map<String, Object> a = new HashMap<>();
                    a.put("type", "PAYMENT_COMPLETED");
                    a.put("amount", p.getAmountPaid());
                    a.put("name", p.getUser() != null ? p.getUser().getFullName() : "");
                    a.put("timestamp", p.getPurchasedAt() != null ? p.getPurchasedAt().toString() : null);
                    activities.add(a);
                });

        appointmentRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .limit(3)
                .forEach(app -> {
                    Map<String, Object> a = new HashMap<>();
                    a.put("type", "APPOINTMENT_CREATED");
                    a.put("name", app.getPatient() != null && app.getPatient().getUser() != null
                            ? app.getPatient().getUser().getFullName() : "");
                    a.put("expertName", app.getPsychologist() != null && app.getPsychologist().getUser() != null
                            ? app.getPsychologist().getUser().getFullName() : "");
                    a.put("timestamp", app.getCreatedAt() != null ? app.getCreatedAt().toString() : null);
                    activities.add(a);
                });

        activities.sort((x, y) -> {
            String tx = (String) x.get("timestamp");
            String ty = (String) y.get("timestamp");
            if (tx == null) return 1;
            if (ty == null) return -1;
            return ty.compareTo(tx);
        });

        return activities.stream().limit(10).collect(Collectors.toList());
    }
}
