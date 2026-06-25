package com.wellcalm.common.event;

/**
 * Event emitted when a new user registers
 * Used for: Welcome email, Analytics
 */
public class UserRegisteredEvent extends BaseEvent {
    private Long userId;
    private String email;
    private String name;
    private String role;
    private String verificationToken;

    public UserRegisteredEvent() {
        super("USER_REGISTERED");
    }

    public UserRegisteredEvent(Long userId, String email, String name, String role) {
        super("USER_REGISTERED");
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.role = role;
    }

    public UserRegisteredEvent(Long userId, String email, String name, String role, String verificationToken) {
        super("USER_REGISTERED");
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.role = role;
        this.verificationToken = verificationToken;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getVerificationToken() {
        return verificationToken;
    }

    public void setVerificationToken(String verificationToken) {
        this.verificationToken = verificationToken;
    }
}
