package com.wellcalm.payment.repository;

import com.wellcalm.common.entity.SessionPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionPackageRepository extends JpaRepository<SessionPackage, Long> {
}
