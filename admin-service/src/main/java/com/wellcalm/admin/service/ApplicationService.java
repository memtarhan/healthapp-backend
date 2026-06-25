package com.wellcalm.admin.service;

import com.wellcalm.admin.repository.*;
import com.wellcalm.common.dto.ExpertApplicationDTO;
import com.wellcalm.common.entity.*;
import com.wellcalm.common.event.ExpertApprovedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ExpertApplicationRepository expertApplicationRepository;
    private final UserRepository userRepository;
    private final ExpertRepository expertRepository;
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public List<ExpertApplicationDTO> getAllApplications() {
        return expertApplicationRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toApplicationDTO)
                .collect(Collectors.toList());
    }

    public ExpertApplicationDTO getApplication(Long id) {
        ExpertApplication application = expertApplicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        return toApplicationDTO(application);
    }

    @Transactional
    public ExpertApplicationDTO approveApplication(Long id, BigDecimal hourlyRate, String adminNotes, Long reviewedBy) {
        ExpertApplication application = expertApplicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new RuntimeException("Application already processed");
        }

        // Create User account
        String temporaryPassword = "ChangeMe123";
        User user = new User();
        user.setEmail(application.getEmail());
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setFullName(application.getFullName());
        user.setPhone(application.getPhone());
        user.setRole(application.getRole());
        user.setEmailVerified(true); // Expert accounts don't need email verification
        user = userRepository.save(user);

        // Create Expert profile
        Expert expert = new Expert();
        expert.setUser(user);
        expert.setBio(application.getBio());
        expert.setLicenseNumber(application.getLicenseNumber());
        expert.setHourlyRate(hourlyRate);
        expert.setApproved(true);
        expert.setActive(true);
        expert.setSessionDurationMinutes(60);
        expert = expertRepository.save(expert);

        // Update application
        application.setStatus(ApplicationStatus.APPROVED);
        application.setHourlyRate(hourlyRate);
        application.setAdminNotes(adminNotes);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedBy(reviewedBy);
        application = expertApplicationRepository.save(application);

        log.info("Approved expert application: {} - User ID: {}, Expert ID: {}",
                application.getId(), user.getId(), expert.getId());

        // Publish event to Kafka
        try {
            ExpertApprovedEvent event = new ExpertApprovedEvent(
                    application.getId(),
                    user.getId(),
                    expert.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole().name(),
                    hourlyRate,
                    temporaryPassword);
            kafkaTemplate.send("expert-approved", event);
            log.info("Published ExpertApprovedEvent for: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to publish ExpertApprovedEvent", e);
        }

        return toApplicationDTO(application);
    }

    @Transactional
    public ExpertApplicationDTO rejectApplication(Long id, String adminNotes, Long reviewedBy) {
        ExpertApplication application = expertApplicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new RuntimeException("Application already processed");
        }

        application.setStatus(ApplicationStatus.REJECTED);
        application.setAdminNotes(adminNotes);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedBy(reviewedBy);
        application = expertApplicationRepository.save(application);

        log.info("Rejected expert application: {}", application.getId());

        return toApplicationDTO(application);
    }

    private ExpertApplicationDTO toApplicationDTO(ExpertApplication application) {
        return ExpertApplicationDTO.builder()
                .id(application.getId())
                .fullName(application.getFullName())
                .email(application.getEmail())
                .phone(application.getPhone())
                .role(application.getRole())
                .specialization(application.getSpecialization())
                .bio(application.getBio())
                .licenseNumber(application.getLicenseNumber())
                .cvUrl(application.getCvUrl())
                .diplomaFiles(application.getDiplomaFiles())
                .certificateFiles(application.getCertificateFiles())
                .title(application.getTitle())
                .experience(application.getExperience())
                .currentWorkplace(application.getCurrentWorkplace())
                .website(application.getWebsite())
                .socialMedia(application.getSocialMedia())
                .languages(application.getLanguages())
                .educationDetails(application.getEducationDetails())
                .status(application.getStatus())
                .adminNotes(application.getAdminNotes())
                .hourlyRate(application.getHourlyRate())
                .createdAt(application.getCreatedAt())
                .reviewedAt(application.getReviewedAt())
                .reviewedBy(application.getReviewedBy())
                .build();
    }
}
