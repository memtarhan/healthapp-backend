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
public class CmsVideoDTO {
    private Long id;
    private String titleTr;
    private String titleEn;
    private String descriptionTr;
    private String descriptionEn;
    private String vimeoId;
    private String thumbnailUrl;
    private String duration;
    private String category;
    private Boolean published;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
