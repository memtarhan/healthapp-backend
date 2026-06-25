package com.wellcalm.core.service;

import com.wellcalm.common.dto.PsychologistDTO;
import com.wellcalm.common.entity.Expert;
import com.wellcalm.core.repository.ExpertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PsychologistService {

    private final ExpertRepository expertRepository;

    public List<PsychologistDTO> getAllApprovedPsychologists() {
        return expertRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public PsychologistDTO getPsychologistById(Long id) {
        Expert expert = expertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expert not found"));
        return toDTO(expert);
    }

    private PsychologistDTO toDTO(Expert expert) {
        return PsychologistDTO.builder()
                .id(expert.getId())
                .userId(expert.getUser().getId())
                .fullName(expert.getUser().getFullName())
                .email(expert.getUser().getEmail())
                .bio(expert.getBio())
                .sessionDurationMinutes(expert.getSessionDurationMinutes())
                .sessionPrice(expert.getSessionPrice())
                .build();
    }

    public PsychologistDTO getPsychologistProfileByUserId(Long userId) {
        Expert expert = expertRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Expert profile not found"));
        return toDTO(expert);
    }
}
