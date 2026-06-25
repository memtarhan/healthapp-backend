package com.wellcalm.cms.service;

import com.wellcalm.cms.dto.CmsPageDTO;
import com.wellcalm.cms.entity.CmsPage;
import com.wellcalm.cms.repository.CmsPageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CmsPageService {

    private final CmsPageRepository repository;

    public List<CmsPageDTO> getAllPages() {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public CmsPageDTO getPageBySlug(String slug) {
        return toDTO(repository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Page not found: " + slug)));
    }

    @Transactional
    public CmsPageDTO createPage(CmsPageDTO dto) {
        CmsPage page = fromDTO(dto);
        page = repository.save(page);
        log.info("Page created: {}", page.getSlug());
        return toDTO(page);
    }

    @Transactional
    public CmsPageDTO updatePage(Long id, CmsPageDTO dto) {
        CmsPage page = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Page not found: " + id));
        if (dto.getSlug() != null) page.setSlug(dto.getSlug());
        if (dto.getTitleTr() != null) page.setTitleTr(dto.getTitleTr());
        if (dto.getTitleEn() != null) page.setTitleEn(dto.getTitleEn());
        if (dto.getContentTr() != null) page.setContentTr(dto.getContentTr());
        if (dto.getContentEn() != null) page.setContentEn(dto.getContentEn());
        if (dto.getMetaTitleTr() != null) page.setMetaTitleTr(dto.getMetaTitleTr());
        if (dto.getMetaTitleEn() != null) page.setMetaTitleEn(dto.getMetaTitleEn());
        if (dto.getMetaDescriptionTr() != null) page.setMetaDescriptionTr(dto.getMetaDescriptionTr());
        if (dto.getMetaDescriptionEn() != null) page.setMetaDescriptionEn(dto.getMetaDescriptionEn());
        if (dto.getStatus() != null) page.setStatus(dto.getStatus());
        page = repository.save(page);
        log.info("Page updated: {}", page.getSlug());
        return toDTO(page);
    }

    @Transactional
    public void deletePage(Long id) {
        repository.deleteById(id);
        log.info("Page deleted: {}", id);
    }

    private CmsPageDTO toDTO(CmsPage p) {
        return CmsPageDTO.builder()
                .id(p.getId())
                .slug(p.getSlug())
                .titleTr(p.getTitleTr())
                .titleEn(p.getTitleEn())
                .contentTr(p.getContentTr())
                .contentEn(p.getContentEn())
                .metaTitleTr(p.getMetaTitleTr())
                .metaTitleEn(p.getMetaTitleEn())
                .metaDescriptionTr(p.getMetaDescriptionTr())
                .metaDescriptionEn(p.getMetaDescriptionEn())
                .status(p.getStatus())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private CmsPage fromDTO(CmsPageDTO dto) {
        return CmsPage.builder()
                .slug(dto.getSlug())
                .titleTr(dto.getTitleTr())
                .titleEn(dto.getTitleEn())
                .contentTr(dto.getContentTr())
                .contentEn(dto.getContentEn())
                .metaTitleTr(dto.getMetaTitleTr())
                .metaTitleEn(dto.getMetaTitleEn())
                .metaDescriptionTr(dto.getMetaDescriptionTr())
                .metaDescriptionEn(dto.getMetaDescriptionEn())
                .status(dto.getStatus() != null ? dto.getStatus() : "draft")
                .build();
    }
}
