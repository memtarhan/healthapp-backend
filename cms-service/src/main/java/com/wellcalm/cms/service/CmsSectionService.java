package com.wellcalm.cms.service;

import com.wellcalm.cms.dto.CmsSectionDTO;
import com.wellcalm.cms.entity.CmsSection;
import com.wellcalm.cms.repository.CmsSectionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CmsSectionService {

    private final CmsSectionRepository repository;

    public CmsSectionDTO getSection(String key) {
        CmsSection section = repository.findBySectionKey(key)
                .orElseThrow(() -> new RuntimeException("Section not found: " + key));
        return toDTO(section);
    }

    public List<CmsSectionDTO> getAllSections() {
        return repository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public CmsSectionDTO saveSection(String key, String contentJson, String updatedBy) {
        CmsSection section = repository.findBySectionKey(key)
                .orElse(CmsSection.builder().sectionKey(key).build());
        section.setContentJson(contentJson);
        section.setUpdatedBy(updatedBy);
        section = repository.save(section);
        log.info("Section saved: {}", key);
        return toDTO(section);
    }

    private CmsSectionDTO toDTO(CmsSection s) {
        return CmsSectionDTO.builder()
                .id(s.getId())
                .sectionKey(s.getSectionKey())
                .contentJson(s.getContentJson())
                .updatedAt(s.getUpdatedAt())
                .updatedBy(s.getUpdatedBy())
                .build();
    }
}
