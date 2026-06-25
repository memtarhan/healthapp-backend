package com.wellcalm.admin.controller;

import com.wellcalm.admin.service.MatchingQuestionService;
import com.wellcalm.common.dto.MatchingQuestionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/matching-questions")
@RequiredArgsConstructor
public class MatchingQuestionController {

    private final MatchingQuestionService service;

    @GetMapping
    public ResponseEntity<List<MatchingQuestionDTO>> getQuestions(
            @RequestParam(required = false) String serviceType) {
        if (serviceType != null) {
            return ResponseEntity.ok(service.getQuestionsByServiceType(serviceType));
        }
        return ResponseEntity.ok(service.getAllQuestions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchingQuestionDTO> getQuestion(@PathVariable Long id) {
        return ResponseEntity.ok(service.getQuestionById(id));
    }

    @PostMapping
    public ResponseEntity<MatchingQuestionDTO> createQuestion(@RequestBody MatchingQuestionDTO dto) {
        return ResponseEntity.ok(service.createQuestion(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MatchingQuestionDTO> updateQuestion(
            @PathVariable Long id, @RequestBody MatchingQuestionDTO dto) {
        return ResponseEntity.ok(service.updateQuestion(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        service.deleteQuestion(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reorder")
    public ResponseEntity<Void> reorderQuestions(@RequestBody Map<String, Object> body) {
        String serviceType = (String) body.get("serviceType");
        @SuppressWarnings("unchecked")
        List<Integer> rawIds = (List<Integer>) body.get("orderedIds");
        List<Long> orderedIds = rawIds.stream().map(i -> i.longValue()).toList();
        service.reorderQuestions(serviceType, orderedIds);
        return ResponseEntity.ok().build();
    }
}
