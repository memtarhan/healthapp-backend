package com.wellcalm.admin.service;

import com.wellcalm.admin.repository.ExpertRepository;
import com.wellcalm.admin.repository.SpecializationRepository;
import com.wellcalm.admin.repository.UserRepository;
import com.wellcalm.common.dto.CreateExpertRequest;
import com.wellcalm.common.dto.PsychologistDTO;
import com.wellcalm.common.dto.SpecializationDTO;
import com.wellcalm.common.entity.Expert;
import com.wellcalm.common.entity.Specialization;
import com.wellcalm.common.entity.User;
import com.wellcalm.common.entity.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpertService {

    private final ExpertRepository expertRepository;
    private final UserRepository userRepository;
    private final SpecializationRepository specializationRepository;
    private final PasswordEncoder passwordEncoder;

    public List<PsychologistDTO> getAllPsychologists() {
        return expertRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::toPsychologistDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PsychologistDTO createExpert(CreateExpertRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use: " + req.getEmail());
        }

        UserRole userRole = UserRole.valueOf(req.getRole().toUpperCase());
        if (!userRole.isExpertRole()) {
            throw new RuntimeException("Invalid expert role: " + req.getRole());
        }

        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName());
        user.setPhone(req.getPhone());
        user.setRole(userRole);
        user = userRepository.save(user);

        Expert expert = new Expert();
        expert.setUser(user);
        expert.setBio(req.getBio());
        expert.setHourlyRate(req.getHourlyRate());
        expert.setApproved(true);
        expert.setActive(true);
        expert.setTcKimlik(req.getTcKimlik());
        expert.setExperienceYears(req.getExperienceYears());
        expert.setCommissionRate(req.getCommissionRate());
        expert.setEducationDetails(req.getEducationDetails());
        expert.setCertificateDetails(req.getCertificateDetails());
        expert.setDocumentDetails(req.getDocumentDetails());
        expert = expertRepository.save(expert);

        // Link specializations
        if (req.getSpecializationIds() != null && !req.getSpecializationIds().isEmpty()) {
            List<Specialization> specs = specializationRepository.findAllById(req.getSpecializationIds());
            expert.setExpertSpecializations(specs);
            expert = expertRepository.save(expert);
        }

        log.info("Created expert: {} with role {}", user.getEmail(), userRole);
        return toPsychologistDTO(expert);
    }

    public PsychologistDTO getExpertById(Long id) {
        Expert expert = expertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expert not found: " + id));
        return toPsychologistDTO(expert);
    }

    @Transactional
    public PsychologistDTO updatePsychologist(Long id, PsychologistDTO dto) {
        Expert expert = expertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expert not found"));

        if (dto.getBio() != null) {
            expert.setBio(dto.getBio());
        }
        if (dto.getSessionDurationMinutes() != null) {
            expert.setSessionDurationMinutes(dto.getSessionDurationMinutes());
        }
        if (dto.getSessionPrice() != null) {
            expert.setSessionPrice(dto.getSessionPrice());
        }
        if (dto.getApproved() != null) {
            expert.setApproved(dto.getApproved());
        }
        if (dto.getActive() != null) {
            expert.setActive(dto.getActive());
        }

        expert = expertRepository.save(expert);

        if (dto.getSpecializationIds() != null) {
            List<Specialization> specs = specializationRepository.findAllById(dto.getSpecializationIds());
            expert.setExpertSpecializations(specs);
            expert = expertRepository.save(expert);
        }

        log.info("Updated expert: {}", id);
        return toPsychologistDTO(expert);
    }

    @Transactional
    public PsychologistDTO approvePsychologist(Long expertId, boolean approved) {
        Expert expert = expertRepository.findById(expertId)
                .orElseThrow(() -> new RuntimeException("Expert not found"));

        expert.setApproved(approved);
        expertRepository.save(expert);

        log.info("Expert {} approval status: {}", expertId, approved);

        return toPsychologistDTO(expert);
    }

    private PsychologistDTO toPsychologistDTO(Expert expert) {
        List<SpecializationDTO> specializationDTOs = expert.getExpertSpecializations() != null
                ? expert.getExpertSpecializations().stream()
                        .map(s -> SpecializationDTO.builder()
                                .id(s.getId())
                                .name(s.getName())
                                .category(s.getCategory())
                                .active(s.getActive())
                                .build())
                        .collect(Collectors.toList())
                : new ArrayList<>();

        return PsychologistDTO.builder()
                .id(expert.getId())
                .userId(expert.getUser().getId())
                .fullName(expert.getUser().getFullName())
                .email(expert.getUser().getEmail())
                .phone(expert.getUser().getPhone())
                .bio(expert.getBio())
                .sessionDurationMinutes(expert.getSessionDurationMinutes())
                .sessionPrice(expert.getSessionPrice())
                .role(expert.getUser().getRole() != null ? expert.getUser().getRole().name() : null)
                .approved(expert.getApproved())
                .active(expert.getActive())
                .createdAt(expert.getUser().getCreatedAt() != null ? expert.getUser().getCreatedAt().toString() : null)
                .hourlyRate(expert.getHourlyRate())
                .tcKimlik(expert.getTcKimlik())
                .experienceYears(expert.getExperienceYears())
                .commissionRate(expert.getCommissionRate())
                .expertSpecializations(specializationDTOs)
                .educationDetails(expert.getEducationDetails())
                .certificateDetails(expert.getCertificateDetails())
                .documentDetails(expert.getDocumentDetails())
                .build();
    }
}
