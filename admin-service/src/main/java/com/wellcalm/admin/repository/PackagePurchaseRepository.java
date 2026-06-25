package com.wellcalm.admin.repository;

import com.wellcalm.common.entity.PackagePurchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PackagePurchaseRepository extends JpaRepository<PackagePurchase, Long> {
    List<PackagePurchase> findAllByOrderByPurchasedAtDesc();

    @Query("SELECT COALESCE(SUM(pp.amountPaid), 0) FROM PackagePurchase pp WHERE pp.status = :status AND pp.purchasedAt >= :start AND pp.purchasedAt < :end")
    BigDecimal sumAmountByStatusAndDateRange(@Param("status") PackagePurchase.PurchaseStatus status, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<PackagePurchase> findTop5ByStatusOrderByPurchasedAtDesc(PackagePurchase.PurchaseStatus status);
}
