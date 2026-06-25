package com.wellcalm.core.service;

import com.wellcalm.common.dto.AvailabilityDTO;
import com.wellcalm.common.dto.ExpertDTO;
import com.wellcalm.common.entity.Availability;
import com.wellcalm.common.entity.Expert;
import com.wellcalm.common.entity.UserRole;
import com.wellcalm.core.repository.AvailabilityRepository;
import com.wellcalm.core.repository.ExpertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for expert-related operations
 * Converts internal Expert entities to frontend-compatible ExpertDTO
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExpertService {

    private final ExpertRepository expertRepository;
    private final AvailabilityRepository availabilityRepository;

    /**
     * Get all approved experts
     */
    public List<ExpertDTO> getAllApprovedExperts() {
        return expertRepository.findByApprovedTrueAndActiveTrue()
                .stream()
                .map(this::toExpertDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get experts filtered by specialty
     */
    public List<ExpertDTO> getExpertsBySpecialty(String specialty) {
        UserRole role = mapSpecialtyToRole(specialty);
        return expertRepository.findByUserRoleAndApprovedTrueAndActiveTrue(role)
                .stream()
                .map(this::toExpertDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get expert by ID
     */
    public ExpertDTO getExpertById(Long id) {
        Expert expert = expertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expert not found with id: " + id));
        return toExpertDTO(expert);
    }

    /**
     * Get availability slots for an expert
     */
    public List<AvailabilityDTO> getExpertAvailability(Long expertId) {
        List<Availability> availabilities = availabilityRepository.findByExpertId(expertId);
        return availabilities.stream()
                .map(this::toAvailabilityDTO)
                .collect(Collectors.toList());
    }

    private ExpertDTO toExpertDTO(Expert expert) {
        ExpertDTO dto = new ExpertDTO();
        dto.setId(String.valueOf(expert.getId()));
        dto.setUserId(String.valueOf(expert.getUser().getId()));
        dto.setName(expert.getUser().getFullName());
        dto.setEmail(expert.getUser().getEmail());
        dto.setPhone(expert.getUser().getPhone());
        dto.setSpecialty(mapRoleToSpecialty(expert.getUser().getRole()));
        dto.setPrice(expert.getSessionPrice());
        dto.setDuration(expert.getSessionDurationMinutes());
        dto.setDescription(expert.getBio());
        dto.setRating(4.5); // Default rating, will be calculated from reviews later
        dto.setReviewCount(0); // Will be calculated from reviews later
        dto.setIsPremium(false); // Can be set based on business logic later

        // Build specializations from DB-backed expertSpecializations
        if (expert.getExpertSpecializations() != null && !expert.getExpertSpecializations().isEmpty()) {
            dto.setSpecializations(expert.getExpertSpecializations().stream()
                    .map(s -> s.getName())
                    .collect(java.util.stream.Collectors.toList()));
            dto.setSpecializationIds(expert.getExpertSpecializations().stream()
                    .map(s -> s.getId())
                    .collect(java.util.stream.Collectors.toList()));
        } else {
            dto.setSpecializations(List.of());
            dto.setSpecializationIds(List.of());
        }

        // Calculate next availability
        dto.setNextAvailability(calculateNextAvailability(expert.getId()));

        return dto;
    }

    private AvailabilityDTO toAvailabilityDTO(Availability availability) {
        return AvailabilityDTO.builder()
                .id(availability.getId())
                .psychologistId(availability.getExpert().getId())
                .dayOfWeek(availability.getDayOfWeek())
                .startTime(availability.getStartTime())
                .endTime(availability.getEndTime())
                .build();
    }

    private String mapRoleToSpecialty(UserRole role) {
        return switch (role) {
            case CLINICAL_PSYCHOLOGIST, PSYCHOLOGIST -> "clinical_psychologist";
            case PSYCHOLOGICAL_COUNSELOR -> "psychological_counselor";
            case PHYSIOTHERAPIST -> "physiotherapist";
            case DIETITIAN -> "dietitian";
            default -> "clinical_psychologist";
        };
    }

    private UserRole mapSpecialtyToRole(String specialty) {
        return switch (specialty.toLowerCase()) {
            case "clinical_psychologist" -> UserRole.CLINICAL_PSYCHOLOGIST;
            case "psychological_counselor" -> UserRole.PSYCHOLOGICAL_COUNSELOR;
            case "physiotherapist" -> UserRole.PHYSIOTHERAPIST;
            case "dietitian" -> UserRole.DIETITIAN;
            default -> UserRole.CLINICAL_PSYCHOLOGIST;
        };
    }

    private String calculateNextAvailability(Long expertId) {
        // For now, return a future date
        // In the future, this should check actual availability slots
        return LocalDateTime.now().plusDays(1).toString();
    }
}
