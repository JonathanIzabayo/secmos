package com.secmos.dto;

import java.time.LocalDateTime;

public class AlertDto {
    private Long alertId;
    private String alertMessage;
    private String severity;
    private LocalDateTime createdAt;
    private boolean isRead;

    // Default constructor
    public AlertDto() {}

    // Constructor with all fields
    public AlertDto(Long alertId, String alertMessage, String severity, LocalDateTime createdAt, boolean isRead) {
        this.alertId = alertId;
        this.alertMessage = alertMessage;
        this.severity = severity;
        this.createdAt = createdAt;
        this.isRead = isRead;
    }

    // Getters and Setters
    public Long getAlertId() {
        return alertId;
    }

    public void setAlertId(Long alertId) {
        this.alertId = alertId;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}