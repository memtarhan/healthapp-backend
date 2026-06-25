package com.wellcalm.admin.controller;

import com.wellcalm.admin.repository.SpecializationRepository;
import com.wellcalm.common.dto.SpecializationDTO;
import com.wellcalm.common.entity.Specialization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/admin/specializations")
@RequiredArgsConstructor
public class SpecializationController {

    private final SpecializationRepository specializationRepository;

    @GetMapping
    public ResponseEntity<List<SpecializationDTO>> getAll(
            @RequestParam(required = false) String category) {
        List<Specialization> all = category != null && !category.isBlank()
                ? specializationRepository.findByCategoryOrderByNameAsc(category)
                : specializationRepository.findAllByOrderByCategoryAscNameAsc();

        return ResponseEntity.ok(all.stream().map(this::toDTO).collect(Collectors.toList()));
    }

    @PostMapping
    public ResponseEntity<SpecializationDTO> create(@RequestBody SpecializationDTO dto) {
        if (specializationRepository.existsByNameAndCategory(dto.getName(), dto.getCategory())) {
            return ResponseEntity.badRequest().build();
        }
        Specialization s = new Specialization();
        s.setName(dto.getName());
        s.setCategory(dto.getCategory());
        s.setActive(dto.getActive() != null ? dto.getActive() : true);
        s = specializationRepository.save(s);
        log.info("Created specialization: {} ({})", s.getName(), s.getCategory());
        return ResponseEntity.ok(toDTO(s));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SpecializationDTO> update(@PathVariable Long id, @RequestBody SpecializationDTO dto) {
        Specialization s = specializationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Specialization not found: " + id));
        if (dto.getName() != null) s.setName(dto.getName());
        if (dto.getCategory() != null) s.setCategory(dto.getCategory());
        if (dto.getActive() != null) s.setActive(dto.getActive());
        s = specializationRepository.save(s);
        return ResponseEntity.ok(toDTO(s));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Boolean>> delete(@PathVariable Long id) {
        specializationRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("deleted", true));
    }

    private SpecializationDTO toDTO(Specialization s) {
        return SpecializationDTO.builder()
                .id(s.getId())
                .name(s.getName())
                .category(s.getCategory())
                .active(s.getActive())
                .build();
    }
}
