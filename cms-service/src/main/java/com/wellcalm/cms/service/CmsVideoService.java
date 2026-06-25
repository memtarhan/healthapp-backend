package com.wellcalm.cms.service;

import com.wellcalm.cms.dto.CmsVideoDTO;
import com.wellcalm.cms.entity.CmsVideo;
import com.wellcalm.cms.repository.CmsVideoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CmsVideoService {

    private final CmsVideoRepository repository;

    public List<CmsVideoDTO> getVideos(String category, Boolean publishedOnly) {
        List<CmsVideo> videos;
        if (category != null && !category.isBlank()) {
            videos = Boolean.TRUE.equals(publishedOnly)
                    ? repository.findByCategoryAndPublishedTrueOrderBySortOrderAscCreatedAtDesc(category)
                    : repository.findByCategoryOrderBySortOrderAscCreatedAtDesc(category);
        } else {
            videos = Boolean.TRUE.equals(publishedOnly)
                    ? repository.findByPublishedTrueOrderBySortOrderAscCreatedAtDesc()
                    : repository.findAllByOrderBySortOrderAscCreatedAtDesc();
        }
        return videos.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public CmsVideoDTO getVideo(Long id) {
        return toDTO(repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found: " + id)));
    }

    @Transactional
    public CmsVideoDTO createVideo(CmsVideoDTO dto) {
        CmsVideo video = fromDTO(dto);
        video = repository.save(video);
        log.info("Video created: {}", video.getId());
        return toDTO(video);
    }

    @Transactional
    public CmsVideoDTO updateVideo(Long id, CmsVideoDTO dto) {
        CmsVideo video = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found: " + id));
        if (dto.getTitleTr() != null) video.setTitleTr(dto.getTitleTr());
        if (dto.getTitleEn() != null) video.setTitleEn(dto.getTitleEn());
        if (dto.getDescriptionTr() != null) video.setDescriptionTr(dto.getDescriptionTr());
        if (dto.getDescriptionEn() != null) video.setDescriptionEn(dto.getDescriptionEn());
        if (dto.getVimeoId() != null) video.setVimeoId(dto.getVimeoId());
        if (dto.getThumbnailUrl() != null) video.setThumbnailUrl(dto.getThumbnailUrl());
        if (dto.getDuration() != null) video.setDuration(dto.getDuration());
        if (dto.getCategory() != null) video.setCategory(dto.getCategory());
        if (dto.getPublished() != null) video.setPublished(dto.getPublished());
        if (dto.getSortOrder() != null) video.setSortOrder(dto.getSortOrder());
        video = repository.save(video);
        log.info("Video updated: {}", video.getId());
        return toDTO(video);
    }

    @Transactional
    public void deleteVideo(Long id) {
        repository.deleteById(id);
        log.info("Video deleted: {}", id);
    }

    private CmsVideoDTO toDTO(CmsVideo v) {
        return CmsVideoDTO.builder()
                .id(v.getId())
                .titleTr(v.getTitleTr())
                .titleEn(v.getTitleEn())
                .descriptionTr(v.getDescriptionTr())
                .descriptionEn(v.getDescriptionEn())
                .vimeoId(v.getVimeoId())
                .thumbnailUrl(v.getThumbnailUrl())
                .duration(v.getDuration())
                .category(v.getCategory())
                .published(v.getPublished())
                .sortOrder(v.getSortOrder())
                .createdAt(v.getCreatedAt())
                .updatedAt(v.getUpdatedAt())
                .build();
    }

    private CmsVideo fromDTO(CmsVideoDTO dto) {
        return CmsVideo.builder()
                .titleTr(dto.getTitleTr())
                .titleEn(dto.getTitleEn())
                .descriptionTr(dto.getDescriptionTr())
                .descriptionEn(dto.getDescriptionEn())
                .vimeoId(dto.getVimeoId())
                .thumbnailUrl(dto.getThumbnailUrl())
                .duration(dto.getDuration())
                .category(dto.getCategory())
                .published(dto.getPublished() != null ? dto.getPublished() : false)
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .build();
    }
}
