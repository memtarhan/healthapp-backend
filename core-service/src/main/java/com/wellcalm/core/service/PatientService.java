package com.wellcalm.core.service;

import com.wellcalm.common.entity.Expert;
import com.wellcalm.common.entity.Patient;
import com.wellcalm.common.entity.UserSessionCredit;
import com.wellcalm.common.entity.PatientAssignedExpert;
import com.wellcalm.common.entity.UserRole;
import com.wellcalm.core.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserSessionCreditRepository userSessionCreditRepository;
    private final SessionPackageRepository sessionPackageRepository;
    private final UserRepository userRepository;
    private final PatientAssignedExpertRepository patientAssignedExpertRepository;
    private final ExpertRepository expertRepository;

    public Patient getPatientById(Long patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + patientId));
    }

    public Patient getPatientByUserId(Long userId) {
        return patientRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient profile not found for user: " + userId));
    }

    public Expert getExpertByUserId(Long userId) {
        return expertRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Expert profile not found for user: " + userId));
    }

    public List<PatientAssignedExpert> getPatientsByExpertId(Long expertId) {
        return patientAssignedExpertRepository.findAllByExpertId(expertId);
    }

    public Optional<Expert> getAssignedExpert(Long patientId, UserRole expertRole) {
        return patientAssignedExpertRepository.findByPatientIdAndExpertRole(patientId, expertRole)
                .map(PatientAssignedExpert::getExpert);
    }

    @Transactional
    public void assignExpert(Long patientId, Long expertId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found: " + patientId));

        Expert expert = expertRepository.findById(expertId)
                .orElseThrow(() -> new RuntimeException("Expert not found: " + expertId));

        // Determine role from expert
        UserRole expertRole = expert.getUser().getRole();

        // Check if already assigned for this role
        Optional<PatientAssignedExpert> existing = patientAssignedExpertRepository
                .findByPatientIdAndExpertRole(patientId, expertRole);

        if (existing.isPresent()) {
            PatientAssignedExpert assignment = existing.get();
            assignment.setExpert(expert);
            assignment.setAssignedAt(LocalDateTime.now());
            patientAssignedExpertRepository.save(assignment);
        } else {
            PatientAssignedExpert assignment = PatientAssignedExpert.builder()
                    .patient(patient)
                    .expert(expert)
                    .expertRole(expertRole)
                    .assignedAt(LocalDateTime.now())
                    .build();
            patientAssignedExpertRepository.save(assignment);
        }
    }

    public UserSessionCredit getCredits(Long patientId) {
        Patient patient = getPatientById(patientId);

        // Try by patientId first, then by userId (for records created without patient link)
        Optional<UserSessionCredit> existing = userSessionCreditRepository.findByPatientId(patientId);
        if (existing.isEmpty()) {
            existing = userSessionCreditRepository.findByUserId(patient.getUser().getId());
        }

        return existing.map(credit -> {
            // Repair missing patient link if needed
            if (credit.getPatient() == null) {
                credit.setPatient(patient);
                return userSessionCreditRepository.save(credit);
            }
            return credit;
        }).orElseGet(() -> {
            UserSessionCredit credit = new UserSessionCredit();
            credit.setPatient(patient);
            credit.setUser(patient.getUser());
            credit.setClinicalPsychologistSessions(0);
            credit.setPsychologicalCounselorSessions(0);
            credit.setDietitianSessions(0);
            credit.setPhysiotherapistSessions(0);
            credit.setTotalSessionsPurchased(0);
            credit.setTotalSessionsUsed(0);
            credit.setCreatedAt(LocalDateTime.now());
            credit.setUpdatedAt(LocalDateTime.now());
            return userSessionCreditRepository.save(credit);
        });
    }

    @Transactional
    public UserSessionCredit addCredits(Long patientId, int sessions, String expertType) {
        UserSessionCredit credit = getCredits(patientId);

        // Add to role-specific sessions based on expert type
        switch (expertType.toUpperCase()) {
            case "CLINICAL_PSYCHOLOGIST":
                credit.setClinicalPsychologistSessions(
                        credit.getClinicalPsychologistSessions() + sessions);
                break;
            case "PSYCHOLOGICAL_COUNSELOR":
                credit.setPsychologicalCounselorSessions(
                        credit.getPsychologicalCounselorSessions() + sessions);
                break;
            case "DIETITIAN":
                credit.setDietitianSessions(
                        credit.getDietitianSessions() + sessions);
                break;
            case "PHYSIOTHERAPIST":
                credit.setPhysiotherapistSessions(
                        credit.getPhysiotherapistSessions() + sessions);
                break;
            default:
                throw new RuntimeException("Invalid expert type: " + expertType);
        }

        // Update totals
        credit.setTotalSessionsPurchased(credit.getTotalSessionsPurchased() + sessions);
        credit.setLastPurchaseAt(LocalDateTime.now());
        credit.setUpdatedAt(LocalDateTime.now());

        log.info("Added {} sessions for patient {} (type: {})", sessions, patientId, expertType);
        return userSessionCreditRepository.save(credit);
    }

    @Transactional
    public boolean useCredit(Long patientId, String expertType) {
        UserSessionCredit credit = getCredits(patientId);

        int available = 0;
        switch (expertType.toUpperCase()) {
            case "CLINICAL_PSYCHOLOGIST":
                available = credit.getClinicalPsychologistSessions();
                if (available > 0) {
                    credit.setClinicalPsychologistSessions(available - 1);
                }
                break;
            case "PSYCHOLOGICAL_COUNSELOR":
                available = credit.getPsychologicalCounselorSessions();
                if (available > 0) {
                    credit.setPsychologicalCounselorSessions(available - 1);
                }
                break;
            case "DIETITIAN":
                available = credit.getDietitianSessions();
                if (available > 0) {
                    credit.setDietitianSessions(available - 1);
                }
                break;
            case "PHYSIOTHERAPIST":
                available = credit.getPhysiotherapistSessions();
                if (available > 0) {
                    credit.setPhysiotherapistSessions(available - 1);
                }
                break;
            default:
                log.warn("Invalid expert type for credit deduction: {}", expertType);
                return false;
        }

        if (available > 0) {
            credit.setTotalSessionsUsed(credit.getTotalSessionsUsed() + 1);
            credit.setLastUsedAt(LocalDateTime.now());
            credit.setUpdatedAt(LocalDateTime.now());
            userSessionCreditRepository.save(credit);
            log.info("Used 1 session for patient {} (type: {})", patientId, expertType);
            return true;
        }

        log.warn("No available sessions for patient {} (type: {})", patientId, expertType);
        return false;
    }
}
