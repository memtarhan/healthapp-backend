package com.wellcalm.core.service;

import com.wellcalm.common.entity.Patient;
import com.wellcalm.common.entity.SessionPackage;
import com.wellcalm.common.entity.UserRole;
import com.wellcalm.common.entity.UserSessionCredit;
import com.wellcalm.common.event.PaymentCompletedEvent;
import com.wellcalm.core.repository.PatientRepository;
import com.wellcalm.core.repository.SessionPackageRepository;
import com.wellcalm.core.repository.UserSessionCreditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final UserSessionCreditRepository userSessionCreditRepository;
    private final PatientRepository patientRepository;
    private final SessionPackageRepository sessionPackageRepository;

    @KafkaListener(topics = "payment-completed", groupId = "core-service-group")
    @Transactional
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        log.info("Received PaymentCompletedEvent for user: {}, package: {}",
                event.getUserId(), event.getPackageId());

        // Find patient by user_id
        Patient patient = patientRepository.findAll().stream()
                .filter(p -> p.getUser().getId().equals(event.getUserId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Patient not found for user: " + event.getUserId()));

        SessionPackage sessionPackage = sessionPackageRepository.findById(event.getPackageId())
                .orElseThrow(() -> new RuntimeException("Package not found"));

        // Find or create user session credit
        Optional<UserSessionCredit> existingCredit = userSessionCreditRepository.findByPatientId(patient.getId());
        UserSessionCredit credit;

        if (existingCredit.isPresent()) {
            credit = existingCredit.get();
        } else {
            credit = UserSessionCredit.builder()
                    .user(patient.getUser())
                    .patient(patient)
                    .clinicalPsychologistSessions(0)
                    .psychologicalCounselorSessions(0)
                    .dietitianSessions(0)
                    .physiotherapistSessions(0)
                    .totalSessionsPurchased(0)
                    .totalSessionsUsed(0)
                    .expiryDate(LocalDateTime.now().plusDays(sessionPackage.getDurationDays()))
                    .build();
        }

        // Add sessions to the correct role-specific field
        int count = sessionPackage.getSessionCount();
        UserRole expertType = sessionPackage.getExpertType();
        switch (expertType) {
            case CLINICAL_PSYCHOLOGIST:
                credit.setClinicalPsychologistSessions(credit.getClinicalPsychologistSessions() + count);
                break;
            case PSYCHOLOGICAL_COUNSELOR:
                credit.setPsychologicalCounselorSessions(credit.getPsychologicalCounselorSessions() + count);
                break;
            case DIETITIAN:
                credit.setDietitianSessions(credit.getDietitianSessions() + count);
                break;
            case PHYSIOTHERAPIST:
                credit.setPhysiotherapistSessions(credit.getPhysiotherapistSessions() + count);
                break;
            default:
                log.warn("Unknown expert type {} for package {}", expertType, sessionPackage.getId());
        }
        credit.setTotalSessionsPurchased(credit.getTotalSessionsPurchased() + count);
        credit.setLastPurchaseAt(LocalDateTime.now());
        log.info("Added {} {} sessions for patient {}. Total remaining: {}",
                count, expertType, patient.getId(), credit.getRemainingCredits());

        // Update expiry date if package has longer duration
        LocalDateTime newExpiry = LocalDateTime.now().plusDays(sessionPackage.getDurationDays());
        if (credit.getExpiryDate() == null || newExpiry.isAfter(credit.getExpiryDate())) {
            credit.setExpiryDate(newExpiry);
        }

        userSessionCreditRepository.save(credit);

        log.info("Successfully processed payment event. Patient {} now has {} credits",
                patient.getId(), credit.getRemainingCredits());
    }
}
