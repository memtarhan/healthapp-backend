package com.wellcalm.core.controller;

import com.wellcalm.common.dto.SpecializationDTO;
import com.wellcalm.common.entity.Specialization;
import com.wellcalm.core.repository.SpecializationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/specializations")
@RequiredArgsConstructor
public class SpecializationController {

    private final SpecializationRepository specializationRepository;

    @GetMapping
    public ResponseEntity<List<SpecializationDTO>> getSpecializations(
            @RequestParam(required = false) String category) {
        List<Specialization> specializations = category != null && !category.isBlank()
                ? specializationRepository.findByCategoryAndActiveTrueOrderByNameAsc(category)
                : specializationRepository.findByActiveTrueOrderByCategoryAscNameAsc();

        List<SpecializationDTO> result = specializations.stream()
                .map(s -> SpecializationDTO.builder()
                        .id(s.getId())
                        .name(s.getName())
                        .category(s.getCategory())
                        .active(s.getActive())
                        .build())
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
}
