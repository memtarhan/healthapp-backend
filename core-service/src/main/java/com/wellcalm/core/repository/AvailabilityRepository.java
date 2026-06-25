package com.wellcalm.core.repository;

import com.wellcalm.common.entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    List<Availability> findByExpertIdAndActiveOrderByDayOfWeekAscStartTimeAsc(Long expertId, Boolean active);
    List<Availability> findByExpertIdOrderByDayOfWeekAscStartTimeAsc(Long expertId);
    List<Availability> findByExpertId(Long expertId);
}
