package com.wellcalm.admin.repository;

import com.wellcalm.common.entity.ExpertEarning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpertEarningRepository extends JpaRepository<ExpertEarning, Long> {
    List<ExpertEarning> findByExpertIdOrderByCreatedAtDesc(Long expertId);
    List<ExpertEarning> findByYearAndMonthOrderByCreatedAtDesc(Integer year, Integer month);
}
