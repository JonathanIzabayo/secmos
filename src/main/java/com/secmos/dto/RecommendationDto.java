package com.secmos.dto;

import java.time.LocalDateTime;

public class RecommendationDto {
    private Long recommendationId;
    private String deviceName;
    private String message;
    private String recommendationType;
    private LocalDateTime generatedAt;
    private boolean isDismissed;

    // Default constructor
    public RecommendationDto() {}

    // Constructor with all fields
    public RecommendationDto(Long recommendationId, String deviceName, String message, 
                             String recommendationType, LocalDateTime generatedAt, boolean isDismissed) {
        this.recommendationId = recommendationId;
        this.deviceName = deviceName;
        this.message = message;
        this.recommendationType = recommendationType;
        this.generatedAt = generatedAt;
        this.isDismissed = isDismissed;
    }

    // Getters and Setters
    public Long getRecommendationId() {
        return recommendationId;
    }

    public void setRecommendationId(Long recommendationId) {
        this.recommendationId = recommendationId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRecommendationType() {
        return recommendationType;
    }

    public void setRecommendationType(String recommendationType) {
        this.recommendationType = recommendationType;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public boolean isDismissed() {
        return isDismissed;
    }

    public void setDismissed(boolean dismissed) {
        isDismissed = dismissed;
    }
}