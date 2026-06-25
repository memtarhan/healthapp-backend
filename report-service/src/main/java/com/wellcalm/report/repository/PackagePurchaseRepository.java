package com.wellcalm.report.repository;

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

    @Query("SELECT COALESCE(SUM(p.amountPaid), 0) FROM PackagePurchase p WHERE p.status = 'COMPLETED' AND p.purchasedAt >= :startDate AND p.purchasedAt < :endDate")
    BigDecimal calculateRevenue(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(p) FROM PackagePurchase p WHERE p.status = 'COMPLETED' AND p.purchasedAt >= :startDate AND p.purchasedAt < :endDate")
    long countCompletedPurchases(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<PackagePurchase> findByStatusAndPurchasedAtBetween(
        PackagePurchase.PurchaseStatus status,
        LocalDateTime startDate,
        LocalDateTime endDate
    );

    @Query("SELECT p.sessionPackage.name, COUNT(p), SUM(p.amountPaid) FROM PackagePurchase p WHERE p.status = 'COMPLETED' GROUP BY p.sessionPackage.name ORDER BY COUNT(p) DESC")
    List<Object[]> findMostPurchasedPackages();
}
