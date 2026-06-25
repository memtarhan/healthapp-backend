package com.wellcalm.admin.service;

import com.wellcalm.admin.repository.MatchingQuestionRepository;
import com.wellcalm.admin.repository.SpecializationRepository;
import com.wellcalm.common.dto.MatchingQuestionDTO;
import com.wellcalm.common.dto.MatchingQuestionOptionDTO;
import com.wellcalm.common.entity.MatchingQuestion;
import com.wellcalm.common.entity.MatchingQuestionOption;
import com.wellcalm.common.entity.Specialization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchingQuestionService {

    private final MatchingQuestionRepository questionRepository;
    private final SpecializationRepository specializationRepository;

    public List<MatchingQuestionDTO> getAllQuestions() {
        return questionRepository.findAllByOrderByServiceTypeAscOrderIndexAsc()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<MatchingQuestionDTO> getQuestionsByServiceType(String serviceType) {
        return questionRepository.findByServiceTypeOrderByOrderIndexAsc(serviceType)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public MatchingQuestionDTO getQuestionById(Long id) {
        MatchingQuestion q = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found: " + id));
        return toDTO(q);
    }

    @Transactional
    public MatchingQuestionDTO createQuestion(MatchingQuestionDTO dto) {
        MatchingQuestion q = new MatchingQuestion();
        updateFromDTO(q, dto);
        q = questionRepository.save(q);
        log.info("Created matching question: {}", q.getId());
        return toDTO(q);
    }

    @Transactional
    public MatchingQuestionDTO updateQuestion(Long id, MatchingQuestionDTO dto) {
        MatchingQuestion q = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found: " + id));
        updateFromDTO(q, dto);
        q = questionRepository.save(q);
        log.info("Updated matching question: {}", id);
        return toDTO(q);
    }

    @Transactional
    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
        log.info("Deleted matching question: {}", id);
    }

    @Transactional
    public void reorderQuestions(String serviceType, List<Long> orderedIds) {
        for (int i = 0; i < orderedIds.size(); i++) {
            int finalI = i;
            questionRepository.findById(orderedIds.get(i)).ifPresent(q -> {
                q.setOrderIndex(finalI + 1);
                questionRepository.save(q);
            });
        }
    }

    private void updateFromDTO(MatchingQuestion q, MatchingQuestionDTO dto) {
        q.setServiceType(dto.getServiceType());
        q.setTitle(dto.getTitle());
        q.setDescription(dto.getDescription());
        q.setQuestionType(dto.getQuestionType());
        q.setOrderIndex(dto.getOrderIndex() != null ? dto.getOrderIndex() : 1);
        q.setIsRequired(dto.getIsRequired() != null ? dto.getIsRequired() : true);
        q.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        q.setCanSkip(dto.getCanSkip() != null ? dto.getCanSkip() : false);
        q.setMaxSelections(dto.getMaxSelections());
        q.setMinValue(dto.getMinValue());
        q.setMaxValue(dto.getMaxValue());

        // Replace all options
        q.getOptions().clear();
        if (dto.getOptions() != null) {
            for (int i = 0; i < dto.getOptions().size(); i++) {
                MatchingQuestionOptionDTO optDto = dto.getOptions().get(i);
                MatchingQuestionOption opt = new MatchingQuestionOption();
                opt.setQuestion(q);
                opt.setLabel(optDto.getLabel());
                opt.setOptionValue(optDto.getOptionValue());
                opt.setOrderIndex(i + 1);
                if (optDto.getSpecializationIds() != null && !optDto.getSpecializationIds().isEmpty()) {
                    List<Specialization> specs = specializationRepository.findAllById(optDto.getSpecializationIds());
                    opt.setSpecializations(specs);
                }
                q.getOptions().add(opt);
            }
        }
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
            dto.setOptions(q.getOptions().stream().map(opt -> {
                MatchingQuestionOptionDTO optDto = new MatchingQuestionOptionDTO();
                optDto.setId(opt.getId());
                optDto.setLabel(opt.getLabel());
                optDto.setOptionValue(opt.getOptionValue());
                optDto.setOrderIndex(opt.getOrderIndex());
                optDto.setSpecializationIds(opt.getSpecializations() != null
                        ? opt.getSpecializations().stream().map(s -> s.getId()).collect(Collectors.toList())
                        : new ArrayList<>());
                return optDto;
            }).collect(Collectors.toList()));
        } else {
            dto.setOptions(new ArrayList<>());
        }
        return dto;
    }
}
