package com.wellcalm.common.event;

import java.util.List;

public class ExpertApplicationEvent extends BaseEvent {
    private Long applicationId;
    private String fullName;
    private String email;
    private String role;
    private String specialization;
    private List<String> adminEmails;

    public ExpertApplicationEvent() {
        super("EXPERT_APPLICATION");
    }

    public ExpertApplicationEvent(Long applicationId, String fullName, String email, String role,
                                   String specialization, List<String> adminEmails) {
        super("EXPERT_APPLICATION");
        this.applicationId = applicationId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.specialization = specialization;
        this.adminEmails = adminEmails;
    }

    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public List<String> getAdminEmails() { return adminEmails; }
    public void setAdminEmails(List<String> adminEmails) { this.adminEmails = adminEmails; }
}
