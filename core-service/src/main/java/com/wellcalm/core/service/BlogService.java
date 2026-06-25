package com.wellcalm.core.service;

import com.wellcalm.common.dto.BlogDTO;
import com.wellcalm.common.entity.Blog;
import com.wellcalm.core.repository.BlogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for blog-related operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogRepository blogRepository;

    /**
     * Get all published blogs with pagination
     */
    public Map<String, Object> getAllBlogs(int page, int limit, List<String> tags, String category) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        List<Blog> blogs;

        if (tags != null && !tags.isEmpty()) {
            blogs = blogRepository.findByTagsContaining(tags);
        } else if (category != null && !category.isBlank()) {
            Page<Blog> blogPage = blogRepository.findByPublishedTrueAndCategoryOrderByPublishedAtDesc(category, pageable);
            blogs = blogPage.getContent();
        } else {
            Page<Blog> blogPage = blogRepository.findByPublishedTrueOrderByPublishedAtDesc(pageable);
            blogs = blogPage.getContent();
        }

        long total = (category != null && !category.isBlank())
                ? blogRepository.findByPublishedTrueAndCategoryOrderByPublishedAtDesc(category).size()
                : blogRepository.findByPublishedTrueOrderByPublishedAtDesc().size();

        Map<String, Object> response = new HashMap<>();
        response.put("blogs", blogs.stream().map(this::toDTO).collect(Collectors.toList()));
        response.put("total", total);

        return response;
    }

    /**
     * Get blog by slug
     */
    public BlogDTO getBlogBySlug(String slug) {
        Blog blog = blogRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Blog not found with slug: " + slug));
        return toDTO(blog);
    }

    /**
     * Get all distinct tags
     */
    public List<String> getAllTags() {
        return blogRepository.findAllDistinctTags();
    }

    /**
     * Create a new blog (admin only)
     */
    @Transactional
    public BlogDTO createBlog(BlogDTO dto) {
        Blog blog = new Blog();
        blog.setTitleTr(dto.getTitle().get("tr"));
        blog.setTitleEn(dto.getTitle().get("en"));
        blog.setSlug(dto.getSlug());
        blog.setExcerptTr(dto.getExcerpt().get("tr"));
        blog.setExcerptEn(dto.getExcerpt().get("en"));
        blog.setContentTr(dto.getContent().get("tr"));
        blog.setContentEn(dto.getContent().get("en"));
        blog.setCoverImage(dto.getCoverImage());
        blog.setTags(dto.getTags());
        blog.setAuthor(dto.getAuthor());
        blog.setReadingTime(dto.getReadingTime());
        blog.setCategory(dto.getCategory());
        blog.setPublished(true);
        blog.setPublishedAt(LocalDateTime.now());

        blog = blogRepository.save(blog);
        log.info("Blog created: {}", blog.getSlug());
        return toDTO(blog);
    }

    /**
     * Update an existing blog (admin only)
     */
    @Transactional
    public BlogDTO updateBlog(Long id, BlogDTO dto) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Blog not found with id: " + id));

        if (dto.getTitle() != null) {
            blog.setTitleTr(dto.getTitle().get("tr"));
            blog.setTitleEn(dto.getTitle().get("en"));
        }
        if (dto.getSlug() != null) {
            blog.setSlug(dto.getSlug());
        }
        if (dto.getExcerpt() != null) {
            blog.setExcerptTr(dto.getExcerpt().get("tr"));
            blog.setExcerptEn(dto.getExcerpt().get("en"));
        }
        if (dto.getContent() != null) {
            blog.setContentTr(dto.getContent().get("tr"));
            blog.setContentEn(dto.getContent().get("en"));
        }
        if (dto.getCoverImage() != null) {
            blog.setCoverImage(dto.getCoverImage());
        }
        if (dto.getTags() != null) {
            blog.setTags(dto.getTags());
        }
        if (dto.getAuthor() != null) {
            blog.setAuthor(dto.getAuthor());
        }
        if (dto.getReadingTime() != null) {
            blog.setReadingTime(dto.getReadingTime());
        }
        if (dto.getCategory() != null) {
            blog.setCategory(dto.getCategory());
        }

        blog = blogRepository.save(blog);
        log.info("Blog updated: {}", blog.getSlug());
        return toDTO(blog);
    }

    /**
     * Delete a blog (admin only)
     */
    @Transactional
    public void deleteBlog(Long id) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Blog not found with id: " + id));
        blogRepository.delete(blog);
        log.info("Blog deleted: {}", blog.getSlug());
    }

    private BlogDTO toDTO(Blog blog) {
        BlogDTO dto = new BlogDTO();
        dto.setId(String.valueOf(blog.getId()));
        dto.setSlug(blog.getSlug());
        dto.setCoverImage(blog.getCoverImage());
        dto.setTags(blog.getTags());
        dto.setAuthor(blog.getAuthor());
        dto.setReadingTime(blog.getReadingTime());
        dto.setCategory(blog.getCategory());
        dto.setPublishedAt(blog.getPublishedAt() != null ? blog.getPublishedAt().toString() : null);

        Map<String, String> title = new HashMap<>();
        title.put("tr", blog.getTitleTr());
        title.put("en", blog.getTitleEn());
        dto.setTitle(title);

        Map<String, String> excerpt = new HashMap<>();
        excerpt.put("tr", blog.getExcerptTr());
        excerpt.put("en", blog.getExcerptEn());
        dto.setExcerpt(excerpt);

        Map<String, String> content = new HashMap<>();
        content.put("tr", blog.getContentTr());
        content.put("en", blog.getContentEn());
        dto.setContent(content);

        return dto;
    }
}
