package com.wellcalm.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Event emitted when a session is completed (5+ minutes)
 * Used for: Session credit deduction, Reporting
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class SessionCompletedEvent extends BaseEvent {
    private Long appointmentId;
    private Long patientId;
    private Long psychologistId;
    private Integer durationSeconds;
    private String roomId;

    public SessionCompletedEvent(Long appointmentId, Long patientId, Long psychologistId, Integer durationSeconds, String roomId) {
        super("SESSION_COMPLETED");
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.psychologistId = psychologistId;
        this.durationSeconds = durationSeconds;
        this.roomId = roomId;
    }

    // Manual getters and setters (Lombok not working with Java 21)
    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getPsychologistId() { return psychologistId; }
    public void setPsychologistId(Long psychologistId) { this.psychologistId = psychologistId; }

    public Integer getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
}
