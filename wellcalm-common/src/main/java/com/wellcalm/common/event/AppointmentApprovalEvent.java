package com.wellcalm.common.event;

import java.time.LocalDateTime;

public class AppointmentApprovalEvent extends BaseEvent {
    private Long appointmentId;
    private Long patientId;
    private Long psychologistId;
    private String patientName;
    private String psychologistName;
    private LocalDateTime startTime;
    private boolean approved;
    private String rejectionReason;
    private String patientEmail;

    public AppointmentApprovalEvent() {
        super("APPOINTMENT_APPROVAL");
    }

    public AppointmentApprovalEvent(Long appointmentId, Long patientId, Long psychologistId,
                                     String patientName, String psychologistName,
                                     LocalDateTime startTime, boolean approved, String rejectionReason) {
        super("APPOINTMENT_APPROVAL");
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.psychologistId = psychologistId;
        this.patientName = patientName;
        this.psychologistName = psychologistName;
        this.startTime = startTime;
        this.approved = approved;
        this.rejectionReason = rejectionReason;
    }

    public AppointmentApprovalEvent(Long appointmentId, Long patientId, Long psychologistId,
                                     String patientName, String psychologistName, String patientEmail,
                                     LocalDateTime startTime, boolean approved, String rejectionReason) {
        super("APPOINTMENT_APPROVAL");
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.psychologistId = psychologistId;
        this.patientName = patientName;
        this.psychologistName = psychologistName;
        this.patientEmail = patientEmail;
        this.startTime = startTime;
        this.approved = approved;
        this.rejectionReason = rejectionReason;
    }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getPsychologistId() { return psychologistId; }
    public void setPsychologistId(Long psychologistId) { this.psychologistId = psychologistId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPsychologistName() { return psychologistName; }
    public void setPsychologistName(String psychologistName) { this.psychologistName = psychologistName; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }
}
