package com.secmos.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recommendations")
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recommendation_id")
    private Long recommendationId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "device_id")
    private Device device;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "recommendation_type")
    private String recommendationType;

    @Column(name = "is_dismissed")
    private boolean isDismissed = false;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt = LocalDateTime.now();

    // Default constructor
    public Recommendation() {}

    // Constructor with fields
    public Recommendation(Long recommendationId, User user, Device device, String message, 
                          String recommendationType, boolean isDismissed, LocalDateTime generatedAt) {
        this.recommendationId = recommendationId;
        this.user = user;
        this.device = device;
        this.message = message;
        this.recommendationType = recommendationType;
        this.isDismissed = isDismissed;
        this.generatedAt = generatedAt;
    }

    // Getters and Setters
    public Long getRecommendationId() {
        return recommendationId;
    }

    public void setRecommendationId(Long recommendationId) {
        this.recommendationId = recommendationId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Device getDevice() {
        return device;
    }

    public void setDevice(Device device) {
        this.device = device;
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

    public boolean isDismissed() {
        return isDismissed;
    }

    public void setDismissed(boolean dismissed) {
        isDismissed = dismissed;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}