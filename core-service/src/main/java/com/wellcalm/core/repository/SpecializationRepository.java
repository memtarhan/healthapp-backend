package com.wellcalm.core.repository;

import com.wellcalm.common.entity.Specialization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecializationRepository extends JpaRepository<Specialization, Long> {
    List<Specialization> findByCategoryAndActiveTrueOrderByNameAsc(String category);
    List<Specialization> findByActiveTrueOrderByCategoryAscNameAsc();
}
