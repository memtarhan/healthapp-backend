package com.wellcalm.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for expert (psychologist, dietitian, etc.) data
 * All IDs are returned as String for frontend compatibility
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpertDTO {
    private String id;
    private String userId;
    private String name;
    private String specialty;
    private Double price;
    private Integer duration;
    private String avatar;
    private Double rating;
    private Integer reviewCount;
    private String description;
    private List<String> specializations;
    private List<Long> specializationIds;
    private Boolean isPremium;
    private String nextAvailability;
    private String email;
    private String phone;

    // Manual getters and setters for compatibility
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getSpecializations() { return specializations; }
    public void setSpecializations(List<String> specializations) { this.specializations = specializations; }

    public List<Long> getSpecializationIds() { return specializationIds; }
    public void setSpecializationIds(List<Long> specializationIds) { this.specializationIds = specializationIds; }

    public Boolean getIsPremium() { return isPremium; }
    public void setIsPremium(Boolean isPremium) { this.isPremium = isPremium; }

    public String getNextAvailability() { return nextAvailability; }
    public void setNextAvailability(String nextAvailability) { this.nextAvailability = nextAvailability; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
