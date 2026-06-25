package com.wellcalm.cms.service;

import com.wellcalm.cms.dto.CmsTestDTO;
import com.wellcalm.cms.entity.CmsTest;
import com.wellcalm.cms.repository.CmsTestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CmsTestService {

    private final CmsTestRepository repository;

    public List<CmsTestDTO> getTests(String category, Boolean publishedOnly) {
        List<CmsTest> tests;
        if (category != null && !category.isBlank()) {
            tests = Boolean.TRUE.equals(publishedOnly)
                    ? repository.findByCategoryAndPublishedTrueOrderBySortOrderAscCreatedAtDesc(category)
                    : repository.findAllByOrderBySortOrderAscCreatedAtDesc().stream()
                        .filter(t -> category.equals(t.getCategory()))
                        .collect(Collectors.toList());
        } else {
            tests = Boolean.TRUE.equals(publishedOnly)
                    ? repository.findByPublishedTrueOrderBySortOrderAscCreatedAtDesc()
                    : repository.findAllByOrderBySortOrderAscCreatedAtDesc();
        }
        return tests.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public CmsTestDTO getTestBySlug(String slug) {
        // Support numeric ID lookup for admin editing
        try {
            Long id = Long.parseLong(slug);
            return toDTO(repository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Test not found: " + slug)));
        } catch (NumberFormatException ignored) {
            // Fall through to slug lookup
        }
        return toDTO(repository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Test not found: " + slug)));
    }

    @Transactional
    public CmsTestDTO createTest(CmsTestDTO dto) {
        CmsTest test = fromDTO(dto);
        test = repository.save(test);
        log.info("Test created: {}", test.getSlug());
        return toDTO(test);
    }

    @Transactional
    public CmsTestDTO updateTest(Long id, CmsTestDTO dto) {
        CmsTest test = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test not found: " + id));
        if (dto.getTitleTr() != null) test.setTitleTr(dto.getTitleTr());
        if (dto.getTitleEn() != null) test.setTitleEn(dto.getTitleEn());
        if (dto.getSlug() != null) test.setSlug(dto.getSlug());
        if (dto.getDescriptionTr() != null) test.setDescriptionTr(dto.getDescriptionTr());
        if (dto.getDescriptionEn() != null) test.setDescriptionEn(dto.getDescriptionEn());
        if (dto.getCategory() != null) test.setCategory(dto.getCategory());
        if (dto.getDurationMinutes() != null) test.setDurationMinutes(dto.getDurationMinutes());
        if (dto.getQuestionsJson() != null) test.setQuestionsJson(dto.getQuestionsJson());
        if (dto.getPublished() != null) test.setPublished(dto.getPublished());
        if (dto.getSortOrder() != null) test.setSortOrder(dto.getSortOrder());
        test = repository.save(test);
        log.info("Test updated: {}", test.getSlug());
        return toDTO(test);
    }

    @Transactional
    public void deleteTest(Long id) {
        repository.deleteById(id);
        log.info("Test deleted: {}", id);
    }

    private CmsTestDTO toDTO(CmsTest t) {
        return CmsTestDTO.builder()
                .id(t.getId())
                .titleTr(t.getTitleTr())
                .titleEn(t.getTitleEn())
                .slug(t.getSlug())
                .descriptionTr(t.getDescriptionTr())
                .descriptionEn(t.getDescriptionEn())
                .category(t.getCategory())
                .durationMinutes(t.getDurationMinutes())
                .questionsJson(t.getQuestionsJson())
                .published(t.getPublished())
                .sortOrder(t.getSortOrder())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }

    private CmsTest fromDTO(CmsTestDTO dto) {
        return CmsTest.builder()
                .titleTr(dto.getTitleTr())
                .titleEn(dto.getTitleEn())
                .slug(dto.getSlug())
                .descriptionTr(dto.getDescriptionTr())
                .descriptionEn(dto.getDescriptionEn())
                .category(dto.getCategory())
                .durationMinutes(dto.getDurationMinutes())
                .questionsJson(dto.getQuestionsJson())
                .published(dto.getPublished() != null ? dto.getPublished() : false)
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .build();
    }
}
