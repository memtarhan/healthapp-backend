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
public class CmsTestDTO {
    private Long id;
    private String titleTr;
    private String titleEn;
    private String slug;
    private String descriptionTr;
    private String descriptionEn;
    private String category;
    private Integer durationMinutes;
    private String questionsJson;
    private Boolean published;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
