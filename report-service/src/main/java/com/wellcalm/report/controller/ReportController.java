package com.wellcalm.report.controller;

import com.wellcalm.report.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * Get overall system statistics
     * GET /api/reports/system
     */
    @GetMapping("/system")
    public ResponseEntity<Map<String, Object>> getSystemStatistics() {
        return ResponseEntity.ok(reportService.getSystemStatistics());
    }

    /**
     * Get daily revenue report
     * GET /api/reports/revenue/daily
     */
    @GetMapping("/revenue/daily")
    public ResponseEntity<Map<String, Object>> getDailyRevenue() {
        return ResponseEntity.ok(reportService.getDailyRevenue());
    }

    /**
     * Get weekly revenue report
     * GET /api/reports/revenue/weekly
     */
    @GetMapping("/revenue/weekly")
    public ResponseEntity<Map<String, Object>> getWeeklyRevenue() {
        return ResponseEntity.ok(reportService.getWeeklyRevenue());
    }

    /**
     * Get monthly revenue report
     * GET /api/reports/revenue/monthly
     */
    @GetMapping("/revenue/monthly")
    public ResponseEntity<Map<String, Object>> getMonthlyRevenue() {
        return ResponseEntity.ok(reportService.getMonthlyRevenue());
    }

    /**
     * Get custom revenue report for date range
     * GET /api/reports/revenue/custom?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
     */
    @GetMapping("/revenue/custom")
    public ResponseEntity<Map<String, Object>> getCustomRevenueReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(reportService.getRevenueReport(startDate, endDate));
    }

    /**
     * Get appointment statistics for date range
     * GET /api/reports/appointments?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
     */
    @GetMapping("/appointments")
    public ResponseEntity<Map<String, Object>> getAppointmentStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(reportService.getAppointmentStatistics(startDate, endDate));
    }

    /**
     * Get user growth report for date range
     * GET /api/reports/users/growth?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
     */
    @GetMapping("/users/growth")
    public ResponseEntity<Map<String, Object>> getUserGrowthReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(reportService.getUserGrowthReport(startDate, endDate));
    }

    /**
     * Get psychologist performance metrics
     * GET /api/reports/psychologists/performance
     */
    @GetMapping("/psychologists/performance")
    public ResponseEntity<Map<String, Object>> getPsychologistPerformance() {
        return ResponseEntity.ok(reportService.getPsychologistPerformance());
    }
}
