package com.wellcalm.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "psychologist_id", nullable = false)
    private Expert expert;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    @Column(unique = true)
    private String roomId;

    private String notes;
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Boolean sessionCompleted = false;

    private Integer sessionDurationSeconds = 0;

    private LocalDateTime sessionStartedAt;

    private LocalDateTime sessionCompletedAt;

    @Column(nullable = false)
    private Boolean creditDeducted = false;

    @Column(nullable = false)
    private Boolean approvedByExpert = false;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (roomId == null) {
            roomId = java.util.UUID.randomUUID().toString();
        }
    }

    public void startSession() {
        if (sessionStartedAt == null) {
            sessionStartedAt = LocalDateTime.now();
        }
    }

    public void updateDuration(int seconds) {
        this.sessionDurationSeconds = seconds;
    }

    public void completeSession() {
        this.sessionCompleted = true;
        this.sessionCompletedAt = LocalDateTime.now();
        this.status = AppointmentStatus.COMPLETED;
    }

    public boolean isEligibleForCompletion() {
        return sessionDurationSeconds != null && sessionDurationSeconds >= 300;
    }

    // Manual getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Expert getExpert() { return expert; }
    public void setExpert(Expert expert) { this.expert = expert; }

    /** @deprecated Use {@link #getExpert()} */
    @Deprecated
    public Expert getPsychologist() { return expert; }
    /** @deprecated Use {@link #setExpert(Expert)} */
    @Deprecated
    public void setPsychologist(Expert expert) { this.expert = expert; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Boolean getSessionCompleted() { return sessionCompleted; }
    public void setSessionCompleted(Boolean sessionCompleted) { this.sessionCompleted = sessionCompleted; }

    public Integer getSessionDurationSeconds() { return sessionDurationSeconds; }
    public void setSessionDurationSeconds(Integer sessionDurationSeconds) { this.sessionDurationSeconds = sessionDurationSeconds; }

    public LocalDateTime getSessionStartedAt() { return sessionStartedAt; }
    public void setSessionStartedAt(LocalDateTime sessionStartedAt) { this.sessionStartedAt = sessionStartedAt; }

    public LocalDateTime getSessionCompletedAt() { return sessionCompletedAt; }
    public void setSessionCompletedAt(LocalDateTime sessionCompletedAt) { this.sessionCompletedAt = sessionCompletedAt; }

    public Boolean getCreditDeducted() { return creditDeducted; }
    public void setCreditDeducted(Boolean creditDeducted) { this.creditDeducted = creditDeducted; }

    public Boolean getApprovedByExpert() { return approvedByExpert; }
    public void setApprovedByExpert(Boolean approvedByExpert) { this.approvedByExpert = approvedByExpert; }
}
