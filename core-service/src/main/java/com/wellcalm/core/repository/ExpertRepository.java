package com.wellcalm.core.repository;

import com.wellcalm.common.entity.Expert;
import com.wellcalm.common.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExpertRepository extends JpaRepository<Expert, Long> {

    Optional<Expert> findByUserId(Long userId);

    List<Expert> findByApprovedTrueAndActiveTrue();

    @Query("SELECT e FROM Expert e WHERE e.user.role = :role AND e.approved = true AND e.active = true")
    List<Expert> findByUserRoleAndApprovedTrueAndActiveTrue(@Param("role") UserRole role);
}
