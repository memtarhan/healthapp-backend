package com.wellcalm.report.service;

import com.wellcalm.common.entity.Appointment;
import com.wellcalm.common.entity.AppointmentStatus;
import com.wellcalm.common.entity.PackagePurchase;
import com.wellcalm.common.entity.UserRole;
import com.wellcalm.report.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final AppointmentRepository appointmentRepository;
    private final PackagePurchaseRepository packagePurchaseRepository;
    private final UserRepository userRepository;
    private final UserSessionCreditRepository sessionCreditRepository;

    public ReportService(
            AppointmentRepository appointmentRepository,
            PackagePurchaseRepository packagePurchaseRepository,
            UserRepository userRepository,
            UserSessionCreditRepository sessionCreditRepository) {
        this.appointmentRepository = appointmentRepository;
        this.packagePurchaseRepository = packagePurchaseRepository;
        this.userRepository = userRepository;
        this.sessionCreditRepository = sessionCreditRepository;
    }

    /**
     * Get overall system statistics
     */
    public Map<String, Object> getSystemStatistics() {
        log.info("Generating system statistics");

        Map<String, Object> stats = new HashMap<>();

        // User statistics
        stats.put("totalUsers", userRepository.count());
        stats.put("totalPatients", userRepository.countByRole(UserRole.PATIENT));
        stats.put("totalPsychologists", userRepository.countByRole(UserRole.CLINICAL_PSYCHOLOGIST) +
                userRepository.countByRole(UserRole.PSYCHOLOGICAL_COUNSELOR) +
                userRepository.countByRole(UserRole.PSYCHOLOGIST));
        stats.put("activeUsers", userRepository.countByRole(UserRole.PATIENT));

        // Appointment statistics
        stats.put("totalAppointments", appointmentRepository.count());
        stats.put("completedAppointments", appointmentRepository.countByStatus(AppointmentStatus.COMPLETED));
        stats.put("scheduledAppointments", appointmentRepository.countByStatus(AppointmentStatus.SCHEDULED));
        stats.put("cancelledAppointments", appointmentRepository.countByStatus(AppointmentStatus.CANCELLED));

        // Session credit statistics
        stats.put("totalRemainingCredits", sessionCreditRepository.sumAllRemainingCredits());
        stats.put("totalUsedCredits", sessionCreditRepository.sumAllUsedCredits());
        stats.put("totalPurchasedCredits", sessionCreditRepository.sumAllPurchasedCredits());
        stats.put("usersWithActiveCredits", sessionCreditRepository.countUsersWithActiveCredits());

        // Revenue statistics (all time)
        stats.put("totalRevenue", calculateTotalRevenue());
        stats.put("totalPurchases", packagePurchaseRepository.count());

        log.info("System statistics generated successfully");
        return stats;
    }

    /**
     * Get revenue report for a date range
     */
    public Map<String, Object> getRevenueReport(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Generating revenue report from {} to {}", startDate, endDate);

        Map<String, Object> report = new HashMap<>();

        BigDecimal revenue = packagePurchaseRepository.calculateRevenue(startDate, endDate);
        long purchaseCount = packagePurchaseRepository.countCompletedPurchases(startDate, endDate);

        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("totalRevenue", revenue);
        report.put("purchaseCount", purchaseCount);
        report.put("averageOrderValue", purchaseCount > 0 ? revenue.divide(BigDecimal.valueOf(purchaseCount), 2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO);

        // Most purchased packages
        List<Object[]> topPackages = packagePurchaseRepository.findMostPurchasedPackages();
        report.put("topPackages", topPackages);

        log.info("Revenue report generated: {} TL from {} purchases", revenue, purchaseCount);
        return report;
    }

    /**
     * Get appointment statistics for a date range
     */
    public Map<String, Object> getAppointmentStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Generating appointment statistics from {} to {}", startDate, endDate);

        Map<String, Object> stats = new HashMap<>();

        long total = appointmentRepository.countByDateRange(startDate, endDate);
        long completed = appointmentRepository.countByStatusAndDateRange(AppointmentStatus.COMPLETED, startDate, endDate);
        long scheduled = appointmentRepository.countByStatusAndDateRange(AppointmentStatus.SCHEDULED, startDate, endDate);
        long cancelled = appointmentRepository.countByStatusAndDateRange(AppointmentStatus.CANCELLED, startDate, endDate);

        stats.put("startDate", startDate);
        stats.put("endDate", endDate);
        stats.put("totalAppointments", total);
        stats.put("completedAppointments", completed);
        stats.put("scheduledAppointments", scheduled);
        stats.put("cancelledAppointments", cancelled);
        stats.put("completionRate", total > 0 ? (completed * 100.0 / total) : 0.0);
        stats.put("cancellationRate", total > 0 ? (cancelled * 100.0 / total) : 0.0);

        log.info("Appointment statistics generated: {} total, {} completed", total, completed);
        return stats;
    }

    /**
     * Get user growth statistics for a date range
     */
    public Map<String, Object> getUserGrowthReport(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Generating user growth report from {} to {}", startDate, endDate);

        Map<String, Object> report = new HashMap<>();

        long newUsers = userRepository.countNewUsers(startDate, endDate);
        long newPatients = userRepository.countNewUsersByRole(UserRole.PATIENT, startDate, endDate);
        long newPsychologists = userRepository.countNewUsersByRole(UserRole.CLINICAL_PSYCHOLOGIST, startDate, endDate) +
                userRepository.countNewUsersByRole(UserRole.PSYCHOLOGICAL_COUNSELOR, startDate, endDate) +
                userRepository.countNewUsersByRole(UserRole.PSYCHOLOGIST, startDate, endDate);

        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("newUsers", newUsers);
        report.put("newPatients", newPatients);
        report.put("newPsychologists", newPsychologists);
        report.put("totalUsers", userRepository.count());

        log.info("User growth report generated: {} new users", newUsers);
        return report;
    }

    /**
     * Get psychologist performance metrics
     */
    public Map<String, Object> getPsychologistPerformance() {
        log.info("Generating psychologist performance metrics");

        Map<String, Object> metrics = new HashMap<>();

        List<Object[]> topPsychologists = appointmentRepository.findTopPsychologistsByCompletedAppointments();
        metrics.put("topPsychologists", topPsychologists);

        log.info("Psychologist performance metrics generated");
        return metrics;
    }

    /**
     * Get daily revenue report
     */
    public Map<String, Object> getDailyRevenue() {
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime tomorrow = today.plusDays(1);
        return getRevenueReport(today, tomorrow);
    }

    /**
     * Get weekly revenue report
     */
    public Map<String, Object> getWeeklyRevenue() {
        LocalDateTime weekStart = LocalDateTime.now().minusWeeks(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime now = LocalDateTime.now();
        return getRevenueReport(weekStart, now);
    }

    /**
     * Get monthly revenue report
     */
    public Map<String, Object> getMonthlyRevenue() {
        LocalDateTime monthStart = LocalDateTime.now().minusMonths(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime now = LocalDateTime.now();
        return getRevenueReport(monthStart, now);
    }

    /**
     * Calculate total revenue (all time)
     */
    private BigDecimal calculateTotalRevenue() {
        List<PackagePurchase> completedPurchases = packagePurchaseRepository.findByStatusAndPurchasedAtBetween(
                PackagePurchase.PurchaseStatus.COMPLETED,
                LocalDateTime.of(2000, 1, 1, 0, 0),
                LocalDateTime.now().plusDays(1)
        );

        BigDecimal total = BigDecimal.ZERO;
        for (PackagePurchase purchase : completedPurchases) {
            if (purchase.getAmountPaid() != null) {
                total = total.add(purchase.getAmountPaid());
            }
        }
        return total;
    }
}
