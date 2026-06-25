package com.wellcalm.core.service;

import com.wellcalm.common.dto.SessionPackageDTO;
import com.wellcalm.common.entity.SessionPackage;
import com.wellcalm.common.entity.UserRole;
import com.wellcalm.core.repository.SessionPackageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionPackageService {

    private final SessionPackageRepository sessionPackageRepository;

    public List<SessionPackageDTO> getAllActivePackages() {
        return sessionPackageRepository.findByActiveTrueOrderBySortOrderAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<SessionPackageDTO> getPackagesByExpertType(UserRole expertType) {
        return sessionPackageRepository.findByExpertTypeAndActiveTrueOrderBySortOrderAsc(expertType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public SessionPackageDTO getPackageById(Long id) {
        SessionPackage pkg = sessionPackageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package not found"));
        return toDTO(pkg);
    }

    @Transactional
    public SessionPackageDTO createPackage(SessionPackageDTO dto) {
        SessionPackage pkg = SessionPackage.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .expertType(dto.getExpertType())
                .sessionCount(dto.getSessionCount())
                .price(dto.getPrice())
                .pricePerSession(dto.getPricePerSession())
                .originalPricePerSession(dto.getOriginalPricePerSession())
                .durationDays(dto.getDurationDays())
                .active(true)
                .isPopular(dto.getIsPopular() != null ? dto.getIsPopular() : false)
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .build();

        pkg = sessionPackageRepository.save(pkg);
        log.info("Created package: {}", pkg.getName());

        return toDTO(pkg);
    }

    @Transactional
    public SessionPackageDTO updatePackage(Long id, SessionPackageDTO dto) {
        SessionPackage pkg = sessionPackageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package not found"));

        pkg.setName(dto.getName());
        pkg.setDescription(dto.getDescription());
        if (dto.getExpertType() != null) {
            pkg.setExpertType(dto.getExpertType());
        }
        pkg.setSessionCount(dto.getSessionCount());
        pkg.setPrice(dto.getPrice());
        if (dto.getPricePerSession() != null) {
            pkg.setPricePerSession(dto.getPricePerSession());
        }
        if (dto.getOriginalPricePerSession() != null) {
            pkg.setOriginalPricePerSession(dto.getOriginalPricePerSession());
        }
        pkg.setDurationDays(dto.getDurationDays());
        pkg.setActive(dto.getActive());
        if (dto.getIsPopular() != null) {
            pkg.setIsPopular(dto.getIsPopular());
        }
        if (dto.getSortOrder() != null) {
            pkg.setSortOrder(dto.getSortOrder());
        }

        pkg = sessionPackageRepository.save(pkg);
        log.info("Updated package: {}", pkg.getName());

        return toDTO(pkg);
    }

    @Transactional
    public void deletePackage(Long id) {
        sessionPackageRepository.deleteById(id);
        log.info("Deleted package id: {}", id);
    }

    private SessionPackageDTO toDTO(SessionPackage pkg) {
        return SessionPackageDTO.builder()
                .id(pkg.getId())
                .name(pkg.getName())
                .description(pkg.getDescription())
                .expertType(pkg.getExpertType())
                .sessionCount(pkg.getSessionCount())
                .price(pkg.getPrice())
                .pricePerSession(pkg.getPricePerSession())
                .originalPricePerSession(pkg.getOriginalPricePerSession())
                .durationDays(pkg.getDurationDays())
                .active(pkg.getActive())
                .isPopular(pkg.getIsPopular())
                .sortOrder(pkg.getSortOrder())
                .build();
    }
}
