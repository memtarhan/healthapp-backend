package com.wellcalm.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Event emitted when payment is completed
 * Used for: Session credit addition, Invoice generation, Mail notification
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PaymentCompletedEvent extends BaseEvent {
    private String paymentId;
    private Long userId;
    private Long packageId;
    private Integer sessionCount;
    private BigDecimal amount;
    private String paymentMethod;

    public PaymentCompletedEvent(String paymentId, Long userId, Long packageId, Integer sessionCount, BigDecimal amount, String paymentMethod) {
        super("PAYMENT_COMPLETED");
        this.paymentId = paymentId;
        this.userId = userId;
        this.packageId = packageId;
        this.sessionCount = sessionCount;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    // Manual getters and setters (Lombok not working with Java 21)
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getPackageId() { return packageId; }
    public void setPackageId(Long packageId) { this.packageId = packageId; }

    public Integer getSessionCount() { return sessionCount; }
    public void setSessionCount(Integer sessionCount) { this.sessionCount = sessionCount; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}
