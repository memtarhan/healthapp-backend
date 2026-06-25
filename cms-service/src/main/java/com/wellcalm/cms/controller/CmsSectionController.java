package com.wellcalm.cms.controller;

import com.wellcalm.cms.dto.CmsSectionDTO;
import com.wellcalm.cms.service.CmsSectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/cms/sections")
@RequiredArgsConstructor
public class CmsSectionController {

    private final CmsSectionService service;

    @GetMapping
    public ResponseEntity<List<CmsSectionDTO>> getAllSections() {
        return ResponseEntity.ok(service.getAllSections());
    }

    @GetMapping("/{key}")
    public ResponseEntity<CmsSectionDTO> getSection(@PathVariable String key) {
        return ResponseEntity.ok(service.getSection(key));
    }

    @PutMapping("/{key}")
    public ResponseEntity<CmsSectionDTO> saveSection(
            @PathVariable String key,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        String contentJson = body.get("contentJson");
        String updatedBy = auth != null ? auth.getName() : "admin";
        return ResponseEntity.ok(service.saveSection(key, contentJson, updatedBy));
    }
}
