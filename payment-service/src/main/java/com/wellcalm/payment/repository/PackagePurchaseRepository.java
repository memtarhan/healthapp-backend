package com.wellcalm.payment.repository;

import com.wellcalm.common.entity.PackagePurchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PackagePurchaseRepository extends JpaRepository<PackagePurchase, Long> {
    List<PackagePurchase> findByUserIdOrderByPurchasedAtDesc(Long userId);

    Optional<PackagePurchase> findByTransactionId(String transactionId);
}
