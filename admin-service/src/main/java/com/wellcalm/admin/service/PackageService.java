package com.wellcalm.admin.service;

import com.wellcalm.admin.dto.AdminAppointmentDTO;
import com.wellcalm.admin.repository.*;
import com.wellcalm.common.entity.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PackageService {

    private final SessionPackageRepository sessionPackageRepository;
    private final AppointmentRepository appointmentRepository;
    private final PackagePurchaseRepository packagePurchaseRepository;
    private final ExpertEarningRepository expertEarningRepository;

    public List<SessionPackage> getAllPackages() {
        return sessionPackageRepository.findAll();
    }

    @Transactional
    public SessionPackage createPackage(SessionPackage sessionPackage) {
        sessionPackage = sessionPackageRepository.save(sessionPackage);
        log.info("Created session package: {}", sessionPackage.getName());
        return sessionPackage;
    }

    @Transactional
    public SessionPackage updatePackage(Long id, SessionPackage updates) {
        SessionPackage sessionPackage = sessionPackageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package not found"));

        if (updates.getName() != null) {
            sessionPackage.setName(updates.getName());
        }
        if (updates.getDescription() != null) {
            sessionPackage.setDescription(updates.getDescription());
        }
        if (updates.getSessionCount() != null) {
            sessionPackage.setSessionCount(updates.getSessionCount());
        }
        if (updates.getPrice() != null) {
            sessionPackage.setPrice(updates.getPrice());
        }
        if (updates.getDurationDays() != null) {
            sessionPackage.setDurationDays(updates.getDurationDays());
        }
        if (updates.getActive() != null) {
            sessionPackage.setActive(updates.getActive());
        }
        if (updates.getSortOrder() != null) {
            sessionPackage.setSortOrder(updates.getSortOrder());
        }
        if (updates.getIsPopular() != null) {
            sessionPackage.setIsPopular(updates.getIsPopular());
        }
        if (updates.getOriginalPricePerSession() != null) {
            sessionPackage.setOriginalPricePerSession(updates.getOriginalPricePerSession());
        }
        if (updates.getPricePerSession() != null) {
            sessionPackage.setPricePerSession(updates.getPricePerSession());
        }

        sessionPackage = sessionPackageRepository.save(sessionPackage);
        log.info("Updated session package: {}", id);

        return sessionPackage;
    }

    @Transactional
    public void deletePackage(Long id) {
        sessionPackageRepository.deleteById(id);
        log.info("Deleted session package: {}", id);
    }

    public List<AdminAppointmentDTO> getAllAppointments() {
        return appointmentRepository.findAllByOrderByStartTimeDesc()
                .stream()
                .map(a -> new AdminAppointmentDTO(
                        a.getId(),
                        a.getPatient() != null && a.getPatient().getUser() != null ? a.getPatient().getUser().getId() : null,
                        a.getPatient() != null && a.getPatient().getUser() != null ? a.getPatient().getUser().getFullName() : null,
                        a.getPsychologist() != null ? a.getPsychologist().getId() : null,
                        a.getPsychologist() != null && a.getPsychologist().getUser() != null ? a.getPsychologist().getUser().getFullName() : null,
                        a.getPsychologist() != null && a.getPsychologist().getUser() != null && a.getPsychologist().getUser().getRole() != null
                                ? a.getPsychologist().getUser().getRole().name() : null,
                        a.getStartTime(),
                        a.getEndTime(),
                        a.getStatus() != null ? a.getStatus().name() : null,
                        a.getRoomId(),
                        a.getNotes()
                ))
                .collect(java.util.stream.Collectors.toList());
    }

    public List<PackagePurchase> getAllPayments() {
        return packagePurchaseRepository.findAllByOrderByPurchasedAtDesc();
    }

    public List<ExpertEarning> getAllEarnings() {
        return expertEarningRepository.findAll();
    }

    public List<ExpertEarning> getEarningsByExpert(Long expertId) {
        return expertEarningRepository.findByExpertIdOrderByCreatedAtDesc(expertId);
    }
}
