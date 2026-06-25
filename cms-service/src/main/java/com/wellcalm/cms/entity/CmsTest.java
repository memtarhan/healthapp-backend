package com.wellcalm.cms.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "cms_tests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title_tr")
    private String titleTr;

    @Column(name = "title_en")
    private String titleEn;

    @Column(unique = true)
    private String slug;

    @Column(name = "description_tr", columnDefinition = "TEXT")
    private String descriptionTr;

    @Column(name = "description_en", columnDefinition = "TEXT")
    private String descriptionEn;

    private String category; // mental-health, physical-health, nutrition

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "questions_json", columnDefinition = "TEXT")
    private String questionsJson;

    @Column(nullable = false)
    private Boolean published = false;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
