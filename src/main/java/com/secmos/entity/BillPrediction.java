package com.secmos.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bill_predictions")
public class BillPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prediction_id")
    private Long predictionId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "prediction_month", nullable = false)
    private String predictionMonth;

    @Column(name = "predicted_amount", nullable = false)
    private Double predictedAmount;

    @Column(name = "actual_amount")
    private Double actualAmount;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt = LocalDateTime.now();

    // Default constructor (REQUIRED for JPA)
    public BillPrediction() {}

    // Constructor with all fields
    public BillPrediction(Long predictionId, User user, String predictionMonth, 
                          Double predictedAmount, Double actualAmount, LocalDateTime generatedAt) {
        this.predictionId = predictionId;
        this.user = user;
        this.predictionMonth = predictionMonth;
        this.predictedAmount = predictedAmount;
        this.actualAmount = actualAmount;
        this.generatedAt = generatedAt;
    }

    // Getters and Setters
    public Long getPredictionId() {
        return predictionId;
    }

    public void setPredictionId(Long predictionId) {
        this.predictionId = predictionId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getPredictionMonth() {
        return predictionMonth;
    }

    public void setPredictionMonth(String predictionMonth) {
        this.predictionMonth = predictionMonth;
    }

    public Double getPredictedAmount() {
        return predictedAmount;
    }

    public void setPredictedAmount(Double predictedAmount) {
        this.predictedAmount = predictedAmount;
    }

    public Double getActualAmount() {
        return actualAmount;
    }

    public void setActualAmount(Double actualAmount) {
        this.actualAmount = actualAmount;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}