package com.wellcalm.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Tracks package purchase history.
 * Records when users buy session packages.
 */
@Entity
@Table(name = "package_purchases")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PackagePurchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "package_id")  // Nullable for admin grants
    private SessionPackage sessionPackage;

    @Column(nullable = false)
    private Integer sessionCount;  // Sessions added

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amountPaid;  // Amount paid (might differ from current price)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseMethod method = PurchaseMethod.ADMIN_GRANT;  // How was it purchased

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseStatus status = PurchaseStatus.COMPLETED;

    private String transactionId;  // External payment transaction ID (if any)
    private String notes;          // Admin notes or description

    private LocalDateTime purchasedAt;

    @PrePersist
    protected void onCreate() {
        purchasedAt = LocalDateTime.now();
    }

    public enum PurchaseMethod {
        ADMIN_GRANT,    // Granted by admin
        CREDIT_CARD,    // Paid via credit card
        BANK_TRANSFER,  // Bank transfer
        PROMOTION,      // Free trial or promotional
        OTHER
    }

    public enum PurchaseStatus {
        PENDING,
        COMPLETED,
        FAILED,
        REFUNDED
    }

    // Getters (Lombok not working in common module)
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public SessionPackage getSessionPackage() {
        return sessionPackage;
    }

    public Integer getSessionCount() {
        return sessionCount;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public PurchaseMethod getMethod() {
        return method;
    }

    public PurchaseStatus getStatus() {
        return status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }
}
