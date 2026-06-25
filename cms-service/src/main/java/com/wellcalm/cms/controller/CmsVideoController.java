package com.wellcalm.cms.controller;

import com.wellcalm.cms.dto.CmsVideoDTO;
import com.wellcalm.cms.service.CmsVideoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/cms/videos")
@RequiredArgsConstructor
public class CmsVideoController {

    private final CmsVideoService service;

    @GetMapping
    public ResponseEntity<List<CmsVideoDTO>> getVideos(
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "false") Boolean published) {
        return ResponseEntity.ok(service.getVideos(category, published));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CmsVideoDTO> getVideo(@PathVariable Long id) {
        return ResponseEntity.ok(service.getVideo(id));
    }

    @PostMapping
    public ResponseEntity<CmsVideoDTO> createVideo(@RequestBody CmsVideoDTO dto) {
        return ResponseEntity.ok(service.createVideo(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CmsVideoDTO> updateVideo(@PathVariable Long id, @RequestBody CmsVideoDTO dto) {
        return ResponseEntity.ok(service.updateVideo(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVideo(@PathVariable Long id) {
        service.deleteVideo(id);
        return ResponseEntity.noContent().build();
    }
}
