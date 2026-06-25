package com.wellcalm.auth.repository;

import com.wellcalm.common.entity.ExpertApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExpertApplicationRepository extends JpaRepository<ExpertApplication, Long> {
    Optional<ExpertApplication> findByEmail(String email);
    boolean existsByEmail(String email);
}
