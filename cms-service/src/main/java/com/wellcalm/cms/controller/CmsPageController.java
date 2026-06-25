package com.wellcalm.cms.controller;

import com.wellcalm.cms.dto.CmsPageDTO;
import com.wellcalm.cms.service.CmsPageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/cms/pages")
@RequiredArgsConstructor
public class CmsPageController {

    private final CmsPageService service;

    @GetMapping
    public ResponseEntity<List<CmsPageDTO>> getAllPages() {
        return ResponseEntity.ok(service.getAllPages());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<CmsPageDTO> getPage(@PathVariable String slug) {
        return ResponseEntity.ok(service.getPageBySlug(slug));
    }

    @PostMapping
    public ResponseEntity<CmsPageDTO> createPage(@RequestBody CmsPageDTO dto) {
        return ResponseEntity.ok(service.createPage(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CmsPageDTO> updatePage(@PathVariable Long id, @RequestBody CmsPageDTO dto) {
        return ResponseEntity.ok(service.updatePage(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePage(@PathVariable Long id) {
        service.deletePage(id);
        return ResponseEntity.noContent().build();
    }
}
