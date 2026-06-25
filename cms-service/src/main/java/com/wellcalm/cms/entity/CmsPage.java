package com.wellcalm.cms.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "cms_pages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsPage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String slug;

    @Column(name = "title_tr")
    private String titleTr;

    @Column(name = "title_en")
    private String titleEn;

    @Column(name = "content_tr", columnDefinition = "TEXT")
    private String contentTr;

    @Column(name = "content_en", columnDefinition = "TEXT")
    private String contentEn;

    @Column(name = "meta_title_tr")
    private String metaTitleTr;

    @Column(name = "meta_title_en")
    private String metaTitleEn;

    @Column(name = "meta_description_tr", columnDefinition = "TEXT")
    private String metaDescriptionTr;

    @Column(name = "meta_description_en", columnDefinition = "TEXT")
    private String metaDescriptionEn;

    private String status; // published, draft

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
