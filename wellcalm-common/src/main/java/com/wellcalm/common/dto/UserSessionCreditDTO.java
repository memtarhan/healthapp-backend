package com.wellcalm.common.dto;

import java.time.LocalDateTime;


public class UserSessionCreditDTO {
    private Long id;
    private Long userId;
    private Integer clinicalPsychologistSessions;
    private Integer psychologicalCounselorSessions;
    private Integer dietitianSessions;
    private Integer physiotherapistSessions;
    private Integer totalSessionsPurchased;
    private Integer totalSessionsUsed;
    private LocalDateTime lastPurchaseAt;
    private LocalDateTime lastUsedAt;

    // Manual getters and setters (Lombok not working with Java 21)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Integer getClinicalPsychologistSessions() { return clinicalPsychologistSessions; }
    public void setClinicalPsychologistSessions(Integer clinicalPsychologistSessions) { this.clinicalPsychologistSessions = clinicalPsychologistSessions; }

    public Integer getPsychologicalCounselorSessions() { return psychologicalCounselorSessions; }
    public void setPsychologicalCounselorSessions(Integer psychologicalCounselorSessions) { this.psychologicalCounselorSessions = psychologicalCounselorSessions; }

    public Integer getDietitianSessions() { return dietitianSessions; }
    public void setDietitianSessions(Integer dietitianSessions) { this.dietitianSessions = dietitianSessions; }

    public Integer getPhysiotherapistSessions() { return physiotherapistSessions; }
    public void setPhysiotherapistSessions(Integer physiotherapistSessions) { this.physiotherapistSessions = physiotherapistSessions; }

    public Integer getTotalSessionsPurchased() { return totalSessionsPurchased; }
    public void setTotalSessionsPurchased(Integer totalSessionsPurchased) { this.totalSessionsPurchased = totalSessionsPurchased; }

    public Integer getTotalSessionsUsed() { return totalSessionsUsed; }
    public void setTotalSessionsUsed(Integer totalSessionsUsed) { this.totalSessionsUsed = totalSessionsUsed; }

    public LocalDateTime getLastPurchaseAt() { return lastPurchaseAt; }
    public void setLastPurchaseAt(LocalDateTime lastPurchaseAt) { this.lastPurchaseAt = lastPurchaseAt; }

    public LocalDateTime getLastUsedAt() { return lastUsedAt; }
    public void setLastUsedAt(LocalDateTime lastUsedAt) { this.lastUsedAt = lastUsedAt; }
}
