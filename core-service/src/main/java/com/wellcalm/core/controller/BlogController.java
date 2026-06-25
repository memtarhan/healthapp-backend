package com.wellcalm.core.controller;

import com.wellcalm.common.dto.BlogDTO;
import com.wellcalm.core.service.BlogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for blog endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    /**
     * Get all published blogs with pagination
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllBlogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(required = false) String category) {
        log.info("Get all blogs request, page: {}, limit: {}, tags: {}, category: {}", page, limit, tags, category);
        return ResponseEntity.ok(blogService.getAllBlogs(page, limit, tags, category));
    }

    /**
     * Get blog by slug
     */
    @GetMapping("/{slug}")
    public ResponseEntity<BlogDTO> getBlogBySlug(@PathVariable String slug) {
        log.info("Get blog by slug: {}", slug);
        return ResponseEntity.ok(blogService.getBlogBySlug(slug));
    }

    /**
     * Get all distinct tags
     */
    @GetMapping("/tags")
    public ResponseEntity<List<String>> getAllTags() {
        log.info("Get all tags request");
        return ResponseEntity.ok(blogService.getAllTags());
    }
}
