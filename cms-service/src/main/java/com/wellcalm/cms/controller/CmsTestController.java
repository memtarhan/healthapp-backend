package com.wellcalm.cms.controller;

import com.wellcalm.cms.dto.CmsTestDTO;
import com.wellcalm.cms.service.CmsTestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/cms/tests")
@RequiredArgsConstructor
public class CmsTestController {

    private final CmsTestService service;

    @GetMapping
    public ResponseEntity<List<CmsTestDTO>> getTests(
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "false") Boolean published) {
        return ResponseEntity.ok(service.getTests(category, published));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<CmsTestDTO> getTest(@PathVariable String slug) {
        return ResponseEntity.ok(service.getTestBySlug(slug));
    }

    @PostMapping
    public ResponseEntity<CmsTestDTO> createTest(@RequestBody CmsTestDTO dto) {
        return ResponseEntity.ok(service.createTest(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CmsTestDTO> updateTest(@PathVariable Long id, @RequestBody CmsTestDTO dto) {
        return ResponseEntity.ok(service.updateTest(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTest(@PathVariable Long id) {
        service.deleteTest(id);
        return ResponseEntity.noContent().build();
    }
}
