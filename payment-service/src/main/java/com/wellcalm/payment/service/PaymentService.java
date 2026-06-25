package com.wellcalm.payment.service;

import com.wellcalm.common.entity.PackagePurchase;
import com.wellcalm.common.entity.SessionPackage;
import com.wellcalm.common.entity.User;
import com.wellcalm.common.event.PaymentCompletedEvent;
import com.wellcalm.payment.config.PayTRConfig;
import com.wellcalm.payment.repository.PackagePurchaseRepository;
import com.wellcalm.payment.repository.SessionPackageRepository;
import com.wellcalm.payment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PackagePurchaseRepository packagePurchaseRepository;
    private final SessionPackageRepository sessionPackageRepository;
    private final UserRepository userRepository;
    private final PayTRConfig payTRConfig;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Initiates a payment for a session package
     */
    @Transactional
    public Map<String, String> initiatePayment(Long userId, Long packageId, String userIp) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        SessionPackage sessionPackage = sessionPackageRepository.findById(packageId)
                .orElseThrow(() -> new RuntimeException("Package not found"));

        // Create payment token
        String paymentToken = UUID.randomUUID().toString();
        String merchantOid = "WC" + System.currentTimeMillis();

        // Create package purchase record
        PackagePurchase purchase = PackagePurchase.builder()
                .user(user)
                .sessionPackage(sessionPackage)
                .sessionCount(sessionPackage.getSessionCount())
                .amountPaid(sessionPackage.getPrice())
                .transactionId(paymentToken)
                .status(PackagePurchase.PurchaseStatus.PENDING)
                .method(PackagePurchase.PurchaseMethod.CREDIT_CARD)
                .build();

        packagePurchaseRepository.save(purchase);

        log.info("Payment initiated for user: {}, package: {}, amount: {}",
                userId, packageId, sessionPackage.getPrice());

        // Generate PayTR token (simplified version for test mode)
        Map<String, String> response = new HashMap<>();

        if (payTRConfig.isTestMode()) {
            // In test mode, return a mock payment URL
            response.put("status", "success");
            response.put("token", paymentToken);
            response.put("payment_url", "http://localhost:8084/api/payment/test-payment?token=" + paymentToken);
            response.put("merchant_oid", merchantOid);
        } else {
            // Real PayTR integration would go here
            String paytrToken = generatePayTRToken(user, sessionPackage, merchantOid, userIp);
            response.put("status", "success");
            response.put("token", paytrToken);
            response.put("payment_url", payTRConfig.getApiUrl() + "?token=" + paytrToken);
            response.put("merchant_oid", merchantOid);
        }

        return response;
    }

    /**
     * Handles payment callback from PayTR
     */
    @Transactional
    public String handlePaymentCallback(Map<String, String> params) {
        String merchantOid = params.get("merchant_oid");
        String status = params.get("status");
        String hash = params.get("hash");

        log.info("Payment callback received. Order: {}, Status: {}", merchantOid, status);

        // Verify hash (simplified for test mode)
        if (!payTRConfig.isTestMode() && !verifyPayTRHash(params, hash)) {
            log.error("Invalid payment hash for order: {}", merchantOid);
            return "FAILED";
        }

        // Find purchase by token or merchant_oid
        // For simplicity, we'll use a query parameter
        String paymentToken = params.get("token");
        if (paymentToken == null) {
            log.error("Payment token not found in callback");
            return "FAILED";
        }

        PackagePurchase purchase = packagePurchaseRepository.findByTransactionId(paymentToken)
                .orElseThrow(() -> new RuntimeException("Purchase not found"));

        if ("success".equals(status)) {
            purchase.setStatus(PackagePurchase.PurchaseStatus.COMPLETED);
            purchase.setPurchasedAt(LocalDateTime.now());
            packagePurchaseRepository.save(purchase);

            // Publish PaymentCompletedEvent to Kafka
            PaymentCompletedEvent event = new PaymentCompletedEvent(
                    paymentToken,
                    purchase.getUser().getId(),
                    purchase.getSessionPackage().getId(),
                    purchase.getSessionPackage().getSessionCount(),
                    purchase.getAmountPaid(),
                    "PAYTR"
            );

            kafkaTemplate.send("payment-completed", event);
            log.info("Published PaymentCompletedEvent for purchase: {}", purchase.getId());

            return "OK";
        } else {
            purchase.setStatus(PackagePurchase.PurchaseStatus.FAILED);
            packagePurchaseRepository.save(purchase);
            return "FAILED";
        }
    }

    /**
     * Test payment completion endpoint (for development)
     */
    @Transactional
    public Map<String, String> completeTestPayment(String token) {
        PackagePurchase purchase = packagePurchaseRepository.findByTransactionId(token)
                .orElseThrow(() -> new RuntimeException("Purchase not found"));

        purchase.setStatus(PackagePurchase.PurchaseStatus.COMPLETED);
        purchase.setPurchasedAt(LocalDateTime.now());
        packagePurchaseRepository.save(purchase);

        // Publish PaymentCompletedEvent to Kafka
        PaymentCompletedEvent event = new PaymentCompletedEvent(
                token,
                purchase.getUser().getId(),
                purchase.getSessionPackage().getId(),
                purchase.getSessionPackage().getSessionCount(),
                purchase.getAmountPaid(),
                "TEST"
        );

        kafkaTemplate.send("payment-completed", event);
        log.info("Test payment completed. Published PaymentCompletedEvent for purchase: {}", purchase.getId());

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Test payment completed successfully");
        response.put("user_id", purchase.getUser().getId().toString());
        response.put("package_id", purchase.getSessionPackage().getId().toString());
        response.put("session_count", purchase.getSessionPackage().getSessionCount().toString());

        return response;
    }

    private String generatePayTRToken(User user, SessionPackage sessionPackage, String merchantOid, String userIp) {
        // Real PayTR token generation logic
        try {
            String hashStr = payTRConfig.getMerchantId() + userIp + merchantOid +
                    user.getEmail() + sessionPackage.getPrice() +
                    payTRConfig.getMerchantSalt();

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(hashStr.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PayTR token", e);
        }
    }

    private boolean verifyPayTRHash(Map<String, String> params, String receivedHash) {
        // Real PayTR hash verification logic
        try {
            String hashStr = params.get("merchant_oid") + payTRConfig.getMerchantSalt() +
                    params.get("status") + params.get("total_amount");

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(hashStr.getBytes(StandardCharsets.UTF_8));
            String calculatedHash = Base64.getEncoder().encodeToString(hash);

            return calculatedHash.equals(receivedHash);
        } catch (Exception e) {
            log.error("Error verifying PayTR hash", e);
            return false;
        }
    }
}
