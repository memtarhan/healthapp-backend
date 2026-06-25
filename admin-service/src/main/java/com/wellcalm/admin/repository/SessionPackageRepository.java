package com.wellcalm.admin.repository;

import com.wellcalm.common.entity.SessionPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SessionPackageRepository extends JpaRepository<SessionPackage, Long> {
    List<SessionPackage> findByActiveOrderBySortOrder(Boolean active);
}
