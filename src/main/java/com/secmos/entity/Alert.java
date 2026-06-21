package com.secmos.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "alert_id")
    private Long alertId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "alert_message", nullable = false, columnDefinition = "TEXT")
    private String alertMessage;

    @Column(name = "severity", nullable = false)
    private String severity;  // Values: "LOW", "MEDIUM", "HIGH"

    @Column(name = "is_read")
    private boolean isRead = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Default constructor (REQUIRED for JPA)
    public Alert() {}

    // Constructor with fields
    public Alert(Long alertId, User user, String alertMessage, String severity, boolean isRead, LocalDateTime createdAt) {
        this.alertId = alertId;
        this.user = user;
        this.alertMessage = alertMessage;
        this.severity = severity;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getAlertId() {
        return alertId;
    }

    public void setAlertId(Long alertId) {
        this.alertId = alertId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getAlertMessage() {
        return alertMessage;
    }

    public void setAlertMessage(String alertMessage) {
        this.alertMessage = alertMessage;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Helper methods for severity
    public boolean isHighSeverity() {
        return "HIGH".equalsIgnoreCase(severity);
    }

    public boolean isMediumSeverity() {
        return "MEDIUM".equalsIgnoreCase(severity);
    }

    public boolean isLowSeverity() {
        return "LOW".equalsIgnoreCase(severity);
    }
}