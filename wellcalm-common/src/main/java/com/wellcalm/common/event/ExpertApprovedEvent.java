package com.wellcalm.common.event;

import java.math.BigDecimal;

public class ExpertApprovedEvent extends BaseEvent {
    private Long applicationId;
    private Long userId;
    private Long psychologistId;
    private String fullName;
    private String email;
    private String role;
    private BigDecimal hourlyRate;

    public ExpertApprovedEvent() {
        super("EXPERT_APPROVED");
    }

    private String temporaryPassword;

    public ExpertApprovedEvent(Long applicationId, Long userId, Long psychologistId,
                               String fullName, String email, String role, BigDecimal hourlyRate) {
        super("EXPERT_APPROVED");
        this.applicationId = applicationId;
        this.userId = userId;
        this.psychologistId = psychologistId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.hourlyRate = hourlyRate;
    }

    public ExpertApprovedEvent(Long applicationId, Long userId, Long psychologistId,
                               String fullName, String email, String role, BigDecimal hourlyRate,
                               String temporaryPassword) {
        super("EXPERT_APPROVED");
        this.applicationId = applicationId;
        this.userId = userId;
        this.psychologistId = psychologistId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.hourlyRate = hourlyRate;
        this.temporaryPassword = temporaryPassword;
    }

    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getPsychologistId() { return psychologistId; }
    public void setPsychologistId(Long psychologistId) { this.psychologistId = psychologistId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }

    public String getTemporaryPassword() { return temporaryPassword; }
    public void setTemporaryPassword(String temporaryPassword) { this.temporaryPassword = temporaryPassword; }
}
