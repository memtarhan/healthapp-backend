package com.wellcalm.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Session packages that users can purchase.
 * Example: 1 session, 5 sessions, 10 sessions packages.
 */
@Entity
@Table(name = "session_packages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;  // e.g., "1 Seans", "5 Seans Paketi"

    private String description;  // Package description

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole expertType;  // Which expert type this package is for

    @Column(nullable = false)
    private Integer sessionCount;  // Number of sessions in this package

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;  // Package price

    @Column(precision = 10, scale = 2)
    private BigDecimal pricePerSession;  // Calculated: price / sessionCount

    @Column(precision = 10, scale = 2)
    private BigDecimal originalPricePerSession;  // Original price before discount

    @Column(nullable = false)
    private Integer durationDays = 365;  // How many days the package is valid for

    @Column(nullable = false)
    private Boolean active = true;  // Is this package currently available for purchase?

    @Column(nullable = false)
    private Boolean isPopular = false;  // Show "Popular" badge

    private Integer sortOrder = 0;  // Display order (lower = shown first)

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (price != null && sessionCount != null && sessionCount > 0) {
            pricePerSession = price.divide(BigDecimal.valueOf(sessionCount), 2, BigDecimal.ROUND_HALF_UP);
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (price != null && sessionCount != null && sessionCount > 0) {
            pricePerSession = price.divide(BigDecimal.valueOf(sessionCount), 2, BigDecimal.ROUND_HALF_UP);
        }
    }

    // Manual getters and setters (Lombok not working with Java 21)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getSessionCount() { return sessionCount; }
    public void setSessionCount(Integer sessionCount) { this.sessionCount = sessionCount; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getPricePerSession() { return pricePerSession; }
    public void setPricePerSession(BigDecimal pricePerSession) { this.pricePerSession = pricePerSession; }

    public Integer getDurationDays() { return durationDays; }
    public void setDurationDays(Integer durationDays) { this.durationDays = durationDays; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public UserRole getExpertType() { return expertType; }
    public void setExpertType(UserRole expertType) { this.expertType = expertType; }

    public BigDecimal getOriginalPricePerSession() { return originalPricePerSession; }
    public void setOriginalPricePerSession(BigDecimal originalPricePerSession) { this.originalPricePerSession = originalPricePerSession; }

    public Boolean getIsPopular() { return isPopular; }
    public void setIsPopular(Boolean isPopular) { this.isPopular = isPopular; }
}
