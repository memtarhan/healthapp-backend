package com.wellcalm.core.controller;

import com.wellcalm.common.dto.MatchingQuestionDTO;
import com.wellcalm.common.dto.MatchingQuestionOptionDTO;
import com.wellcalm.common.entity.MatchingQuestion;
import com.wellcalm.common.entity.MatchingQuestionOption;
import com.wellcalm.core.repository.MatchingQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/matching-questions")
@RequiredArgsConstructor
public class MatchingQuestionController {

    private final MatchingQuestionRepository questionRepository;

    @GetMapping
    public ResponseEntity<List<MatchingQuestionDTO>> getQuestions(
            @RequestParam(required = false) String serviceType) {
        List<MatchingQuestion> questions;
        if (serviceType != null) {
            questions = questionRepository.findByIsActiveTrueAndServiceTypeOrderByOrderIndexAsc(serviceType);
        } else {
            questions = questionRepository.findByIsActiveTrueOrderByServiceTypeAscOrderIndexAsc();
        }
        return ResponseEntity.ok(questions.stream().map(this::toDTO).collect(Collectors.toList()));
    }

    private MatchingQuestionDTO toDTO(MatchingQuestion q) {
        MatchingQuestionDTO dto = new MatchingQuestionDTO();
        dto.setId(q.getId());
        dto.setServiceType(q.getServiceType());
        dto.setTitle(q.getTitle());
        dto.setDescription(q.getDescription());
        dto.setQuestionType(q.getQuestionType());
        dto.setOrderIndex(q.getOrderIndex());
        dto.setIsRequired(q.getIsRequired());
        dto.setIsActive(q.getIsActive());
        dto.setCanSkip(q.getCanSkip());
        dto.setMaxSelections(q.getMaxSelections());
        dto.setMinValue(q.getMinValue());
        dto.setMaxValue(q.getMaxValue());

        if (q.getOptions() != null) {
            dto.setOptions(q.getOptions().stream()
                    .map(this::toOptionDTO)
                    .collect(Collectors.toList()));
        } else {
            dto.setOptions(new ArrayList<>());
        }
        return dto;
    }

    private MatchingQuestionOptionDTO toOptionDTO(MatchingQuestionOption opt) {
        MatchingQuestionOptionDTO optDto = new MatchingQuestionOptionDTO();
        optDto.setId(opt.getId());
        optDto.setLabel(opt.getLabel());
        optDto.setOptionValue(opt.getOptionValue());
        optDto.setOrderIndex(opt.getOrderIndex());
        optDto.setSpecializationIds(opt.getSpecializations() != null
                ? opt.getSpecializations().stream().map(s -> s.getId()).collect(Collectors.toList())
                : new ArrayList<>());
        return optDto;
    }
}
