package com.wellcalm.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoCallSessionDTO {
    private Long id;
    private Long appointmentId;
    private String roomId;
    private String peerSessionId;
    private Long patientId;
    private String patientName;
    private Long psychologistId;
    private String psychologistName;
    private LocalDateTime patientEnterTime;
    private LocalDateTime expertEnterTime;
    private LocalDateTime endTime;
    private Integer durationMinutes;
    private String status;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getPeerSessionId() { return peerSessionId; }
    public void setPeerSessionId(String peerSessionId) { this.peerSessionId = peerSessionId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public Long getPsychologistId() { return psychologistId; }
    public void setPsychologistId(Long psychologistId) { this.psychologistId = psychologistId; }

    public String getPsychologistName() { return psychologistName; }
    public void setPsychologistName(String psychologistName) { this.psychologistName = psychologistName; }

    public LocalDateTime getPatientEnterTime() { return patientEnterTime; }
    public void setPatientEnterTime(LocalDateTime patientEnterTime) { this.patientEnterTime = patientEnterTime; }

    public LocalDateTime getExpertEnterTime() { return expertEnterTime; }
    public void setExpertEnterTime(LocalDateTime expertEnterTime) { this.expertEnterTime = expertEnterTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
