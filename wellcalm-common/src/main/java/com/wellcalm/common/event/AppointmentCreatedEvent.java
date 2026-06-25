package com.wellcalm.common.event;

import java.time.LocalDateTime;

/**
 * Event emitted when a new appointment is created
 * Used for: Mail notification, Session credit check
 */
public class AppointmentCreatedEvent extends BaseEvent {
    private Long appointmentId;
    private Long patientId;
    private Long psychologistId;
    private LocalDateTime startTime;
    private String roomId;
    private String patientEmail;
    private String patientName;
    private String psychologistName;

    public AppointmentCreatedEvent() {
        super("APPOINTMENT_CREATED");
    }

    public AppointmentCreatedEvent(Long appointmentId, Long patientId, Long psychologistId,
                                    LocalDateTime startTime, String roomId) {
        super("APPOINTMENT_CREATED");
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.psychologistId = psychologistId;
        this.startTime = startTime;
        this.roomId = roomId;
    }

    public AppointmentCreatedEvent(Long appointmentId, Long patientId, Long psychologistId,
                                    LocalDateTime startTime, String roomId,
                                    String patientEmail, String patientName, String psychologistName) {
        super("APPOINTMENT_CREATED");
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.psychologistId = psychologistId;
        this.startTime = startTime;
        this.roomId = roomId;
        this.patientEmail = patientEmail;
        this.patientName = patientName;
        this.psychologistName = psychologistName;
    }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getPsychologistId() { return psychologistId; }
    public void setPsychologistId(Long psychologistId) { this.psychologistId = psychologistId; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPsychologistName() { return psychologistName; }
    public void setPsychologistName(String psychologistName) { this.psychologistName = psychologistName; }
}
