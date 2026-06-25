package com.wellcalm.payment.controller;

import com.wellcalm.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Initiates a payment for a session package
     */
    @PostMapping("/initiate")
    public ResponseEntity<Map<String, String>> initiatePayment(
            @RequestParam Long userId,
            @RequestParam Long packageId,
            HttpServletRequest request) {

        String userIp = request.getRemoteAddr();
        Map<String, String> response = paymentService.initiatePayment(userId, packageId, userIp);

        return ResponseEntity.ok(response);
    }

    /**
     * PayTR callback endpoint
     */
    @PostMapping("/callback")
    public ResponseEntity<String> paymentCallback(@RequestParam Map<String, String> params) {
        String result = paymentService.handlePaymentCallback(params);
        return ResponseEntity.ok(result);
    }

    /**
     * Test payment completion (for development)
     */
    @PostMapping("/test-payment")
    public ResponseEntity<Map<String, String>> completeTestPayment(@RequestParam String token) {
        Map<String, String> response = paymentService.completeTestPayment(token);
        return ResponseEntity.ok(response);
    }

    /**
     * Get payment status
     */
    @GetMapping("/status/{token}")
    public ResponseEntity<Map<String, String>> getPaymentStatus(@PathVariable String token) {
        // Implementation would check payment status from database
        Map<String, String> response = new HashMap<>();
        response.put("status", "pending");
        return ResponseEntity.ok(response);
    }
}
