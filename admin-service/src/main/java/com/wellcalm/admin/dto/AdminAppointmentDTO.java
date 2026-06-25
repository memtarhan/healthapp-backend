package com.wellcalm.admin.dto;

import java.time.LocalDateTime;

public class AdminAppointmentDTO {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long expertId;
    private String expertName;
    private String expertRole;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String roomId;
    private String notes;

    public AdminAppointmentDTO() {}

    public AdminAppointmentDTO(Long id, Long patientId, String patientName, Long expertId,
                                String expertName, String expertRole, LocalDateTime startTime,
                                LocalDateTime endTime, String status, String roomId, String notes) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.expertId = expertId;
        this.expertName = expertName;
        this.expertRole = expertRole;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.roomId = roomId;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public Long getExpertId() { return expertId; }
    public void setExpertId(Long expertId) { this.expertId = expertId; }

    public String getExpertName() { return expertName; }
    public void setExpertName(String expertName) { this.expertName = expertName; }

    public String getExpertRole() { return expertRole; }
    public void setExpertRole(String expertRole) { this.expertRole = expertRole; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
