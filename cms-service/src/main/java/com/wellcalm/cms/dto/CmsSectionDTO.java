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
public class CmsSectionDTO {
    private Long id;
    private String sectionKey;
    private String contentJson;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
