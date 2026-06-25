package com.wellcalm.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO for blog data returned to frontend
 * ID is returned as String for frontend compatibility
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlogDTO {
    private String id;
    private Map<String, String> title; // {tr: "...", en: "..."}
    private String slug;
    private Map<String, String> excerpt; // {tr: "...", en: "..."}
    private Map<String, String> content; // {tr: "...", en: "..."}
    private String coverImage;
    private List<String> tags;
    private String author;
    private String publishedAt; // ISO date string
    private Integer readingTime;
    private String category; // mental-health, physical-health, nutrition

    // Manual getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Map<String, String> getTitle() { return title; }
    public void setTitle(Map<String, String> title) { this.title = title; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public Map<String, String> getExcerpt() { return excerpt; }
    public void setExcerpt(Map<String, String> excerpt) { this.excerpt = excerpt; }

    public Map<String, String> getContent() { return content; }
    public void setContent(Map<String, String> content) { this.content = content; }

    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getPublishedAt() { return publishedAt; }
    public void setPublishedAt(String publishedAt) { this.publishedAt = publishedAt; }

    public Integer getReadingTime() { return readingTime; }
    public void setReadingTime(Integer readingTime) { this.readingTime = readingTime; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
