package com.wellcalm.cms.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsPageDTO {
    private Long id;
    private String slug;
    private String titleTr;
    private String titleEn;
    private String contentTr;
    private String contentEn;
    private String metaTitleTr;
    private String metaTitleEn;
    private String metaDescriptionTr;
    private String metaDescriptionEn;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
