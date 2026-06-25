package com.wellcalm.core.repository;

import com.wellcalm.common.entity.SessionPackage;
import com.wellcalm.common.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SessionPackageRepository extends JpaRepository<SessionPackage, Long> {
    List<SessionPackage> findByActiveTrue();
    List<SessionPackage> findByActiveTrueOrderByPriceAsc();
    List<SessionPackage> findByActiveTrueOrderBySortOrderAsc();
    List<SessionPackage> findByExpertTypeAndActiveTrueOrderBySortOrderAsc(UserRole expertType);
}
