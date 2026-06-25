package com.wellcalm.admin.repository;

import com.wellcalm.common.entity.ApplicationStatus;
import com.wellcalm.common.entity.ExpertApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpertApplicationRepository extends JpaRepository<ExpertApplication, Long> {
    List<ExpertApplication> findAllByOrderByCreatedAtDesc();
    List<ExpertApplication> findByStatus(ApplicationStatus status);
}
