package com.wellcalm.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PsychologistDTO {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String bio;
    private Integer sessionDurationMinutes;
    private Double sessionPrice;
    private List<AvailabilityDTO> availabilities;

    // New fields
    private String role;
    private Boolean approved;
    private Boolean active;
    private String createdAt;
    private BigDecimal hourlyRate;
    private String tcKimlik;
    private Integer experienceYears;
    private BigDecimal commissionRate;
    private List<SpecializationDTO> expertSpecializations;
    private List<Long> specializationIds; // for update requests
    private String educationDetails;
    private String certificateDetails;
    private String documentDetails;

    // Manual getters and setters (Lombok not working with Java 21)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public Integer getSessionDurationMinutes() { return sessionDurationMinutes; }
    public void setSessionDurationMinutes(Integer sessionDurationMinutes) { this.sessionDurationMinutes = sessionDurationMinutes; }

    public Double getSessionPrice() { return sessionPrice; }
    public void setSessionPrice(Double sessionPrice) { this.sessionPrice = sessionPrice; }

    public List<AvailabilityDTO> getAvailabilities() { return availabilities; }
    public void setAvailabilities(List<AvailabilityDTO> availabilities) { this.availabilities = availabilities; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Boolean getApproved() { return approved; }
    public void setApproved(Boolean approved) { this.approved = approved; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }

    public String getTcKimlik() { return tcKimlik; }
    public void setTcKimlik(String tcKimlik) { this.tcKimlik = tcKimlik; }

    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }

    public BigDecimal getCommissionRate() { return commissionRate; }
    public void setCommissionRate(BigDecimal commissionRate) { this.commissionRate = commissionRate; }

    public List<SpecializationDTO> getExpertSpecializations() { return expertSpecializations; }
    public void setExpertSpecializations(List<SpecializationDTO> expertSpecializations) { this.expertSpecializations = expertSpecializations; }

    public List<Long> getSpecializationIds() { return specializationIds; }
    public void setSpecializationIds(List<Long> specializationIds) { this.specializationIds = specializationIds; }

    public String getEducationDetails() { return educationDetails; }
    public void setEducationDetails(String educationDetails) { this.educationDetails = educationDetails; }

    public String getCertificateDetails() { return certificateDetails; }
    public void setCertificateDetails(String certificateDetails) { this.certificateDetails = certificateDetails; }

    public String getDocumentDetails() { return documentDetails; }
    public void setDocumentDetails(String documentDetails) { this.documentDetails = documentDetails; }
}
