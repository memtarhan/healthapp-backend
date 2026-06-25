package com.wellcalm.common.dto;

import com.wellcalm.common.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionPackageDTO {
    private Long id;
    private String name;
    private String description;
    private UserRole expertType;
    private Integer sessionCount;
    private BigDecimal price;
    private BigDecimal pricePerSession;
    private BigDecimal originalPricePerSession;
    private Integer durationDays;
    private Boolean active;
    private Boolean isPopular;
    private Integer sortOrder;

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

    public UserRole getExpertType() { return expertType; }
    public void setExpertType(UserRole expertType) { this.expertType = expertType; }

    public BigDecimal getOriginalPricePerSession() { return originalPricePerSession; }
    public void setOriginalPricePerSession(BigDecimal originalPricePerSession) { this.originalPricePerSession = originalPricePerSession; }

    public Boolean getIsPopular() { return isPopular; }
    public void setIsPopular(Boolean isPopular) { this.isPopular = isPopular; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
