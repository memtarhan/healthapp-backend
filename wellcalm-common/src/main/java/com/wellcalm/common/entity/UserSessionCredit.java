package com.wellcalm.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Tracks user's session credits/rights.
 * Each user has one record that tracks their remaining sessions.
 */
@Entity
@Table(name = "user_session_credits")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSessionCredit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    // Role-specific session credits
    @Column(nullable = false)
    private Integer clinicalPsychologistSessions = 0;

    @Column(nullable = false)
    private Integer psychologicalCounselorSessions = 0;

    @Column(nullable = false)
    private Integer dietitianSessions = 0;

    @Column(nullable = false)
    private Integer physiotherapistSessions = 0;

    /**
     * Computed: sum of all role-specific session credits
     */
    public Integer getRemainingCredits() {
        return clinicalPsychologistSessions + psychologicalCounselorSessions + dietitianSessions
                + physiotherapistSessions;
    }

    @Column(nullable = false)
    private Integer totalSessionsPurchased = 0; // Lifetime total purchased

    @Column(nullable = false)
    private Integer totalSessionsUsed = 0; // Lifetime total used

    private LocalDateTime lastPurchaseAt; // Last package purchase date
    private LocalDateTime lastUsedAt; // Last session completion date
    private LocalDateTime expiryDate; // Expiry date for session credits

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Manual getters and setters (Lombok not working with Java 21)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Integer getTotalSessionsPurchased() {
        return totalSessionsPurchased;
    }

    public void setTotalSessionsPurchased(Integer totalSessionsPurchased) {
        this.totalSessionsPurchased = totalSessionsPurchased;
    }

    public Integer getTotalSessionsUsed() {
        return totalSessionsUsed;
    }

    public void setTotalSessionsUsed(Integer totalSessionsUsed) {
        this.totalSessionsUsed = totalSessionsUsed;
    }

    public LocalDateTime getLastPurchaseAt() {
        return lastPurchaseAt;
    }

    public void setLastPurchaseAt(LocalDateTime lastPurchaseAt) {
        this.lastPurchaseAt = lastPurchaseAt;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getClinicalPsychologistSessions() {
        return clinicalPsychologistSessions;
    }

    public void setClinicalPsychologistSessions(Integer clinicalPsychologistSessions) {
        this.clinicalPsychologistSessions = clinicalPsychologistSessions;
    }

    public Integer getPsychologicalCounselorSessions() {
        return psychologicalCounselorSessions;
    }

    public void setPsychologicalCounselorSessions(Integer psychologicalCounselorSessions) {
        this.psychologicalCounselorSessions = psychologicalCounselorSessions;
    }

    public Integer getDietitianSessions() {
        return dietitianSessions;
    }

    public void setDietitianSessions(Integer dietitianSessions) {
        this.dietitianSessions = dietitianSessions;
    }

    public Integer getPhysiotherapistSessions() {
        return physiotherapistSessions;
    }

    public void setPhysiotherapistSessions(Integer physiotherapistSessions) {
        this.physiotherapistSessions = physiotherapistSessions;
    }
}
