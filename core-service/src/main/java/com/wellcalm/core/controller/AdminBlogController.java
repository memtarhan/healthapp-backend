package com.wellcalm.core.controller;

import com.wellcalm.common.dto.BlogDTO;
import com.wellcalm.core.service.BlogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for admin blog management endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/blogs")
@RequiredArgsConstructor
public class AdminBlogController {

    private final BlogService blogService;

    /**
     * Create a new blog (admin only)
     */
    @PostMapping
    public ResponseEntity<BlogDTO> createBlog(@RequestBody BlogDTO blogDTO) {
        log.info("Create blog request: {}", blogDTO.getSlug());
        return ResponseEntity.ok(blogService.createBlog(blogDTO));
    }

    /**
     * Update an existing blog (admin only)
     */
    @PutMapping("/{id}")
    public ResponseEntity<BlogDTO> updateBlog(@PathVariable Long id, @RequestBody BlogDTO blogDTO) {
        log.info("Update blog request, id: {}", id);
        return ResponseEntity.ok(blogService.updateBlog(id, blogDTO));
    }

    /**
     * Delete a blog (admin only)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable Long id) {
        log.info("Delete blog request, id: {}", id);
        blogService.deleteBlog(id);
        return ResponseEntity.noContent().build();
    }
}
