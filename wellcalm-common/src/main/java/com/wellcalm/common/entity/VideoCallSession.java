package com.wellcalm.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "video_call_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VideoCallSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "psychologist_id", nullable = false)
    private Expert expert;

    /** Unique ID for PeerJS peer registration. Generated once per session. */
    @Column(name = "peer_session_id")
    private String peerSessionId;

    /** When the patient entered the video call */
    @Column(name = "patient_enter_time")
    private LocalDateTime patientEnterTime;

    /** When the expert entered the video call */
    @Column(name = "expert_enter_time")
    private LocalDateTime expertEnterTime;

    /** When the session ended (both sides left or call finished) */
    private LocalDateTime endTime;

    private Integer durationMinutes;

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

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Expert getExpert() { return expert; }
    public void setExpert(Expert expert) { this.expert = expert; }

    /** @deprecated Use {@link #getExpert()} */
    @Deprecated
    public Expert getPsychologist() { return expert; }
    /** @deprecated Use {@link #setExpert(Expert)} */
    @Deprecated
    public void setPsychologist(Expert expert) { this.expert = expert; }

    public String getPeerSessionId() { return peerSessionId; }
    public void setPeerSessionId(String peerSessionId) { this.peerSessionId = peerSessionId; }

    public LocalDateTime getPatientEnterTime() { return patientEnterTime; }
    public void setPatientEnterTime(LocalDateTime patientEnterTime) { this.patientEnterTime = patientEnterTime; }

    public LocalDateTime getExpertEnterTime() { return expertEnterTime; }
    public void setExpertEnterTime(LocalDateTime expertEnterTime) { this.expertEnterTime = expertEnterTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
