package com.secmos.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "device_analysis")
public class DeviceAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "analysis_id")
    private Long analysisId;

    @ManyToOne
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "analysis_period", nullable = false)
    private String analysisPeriod;

    @Column(name = "total_consumption", nullable = false)
    private Double totalConsumption;

    @Column(name = "consumption_level", nullable = false)
    private String consumptionLevel;  // "LOW", "MEDIUM", "HIGH" as String

    @Column(name = "efficiency_score", nullable = false)
    private Double efficiencyScore;

    @Column(name = "analyzed_at")
    private LocalDateTime analyzedAt = LocalDateTime.now();

    // Default constructor (REQUIRED for JPA)
    public DeviceAnalysis() {}

    // Constructor with all fields
    public DeviceAnalysis(Long analysisId, Device device, String analysisPeriod, 
                          Double totalConsumption, String consumptionLevel, 
                          Double efficiencyScore, LocalDateTime analyzedAt) {
        this.analysisId = analysisId;
        this.device = device;
        this.analysisPeriod = analysisPeriod;
        this.totalConsumption = totalConsumption;
        this.consumptionLevel = consumptionLevel;
        this.efficiencyScore = efficiencyScore;
        this.analyzedAt = analyzedAt;
    }

    // Getters and Setters
    public Long getAnalysisId() {
        return analysisId;
    }

    public void setAnalysisId(Long analysisId) {
        this.analysisId = analysisId;
    }

    public Device getDevice() {
        return device;
    }

    public void setDevice(Device device) {
        this.device = device;
    }

    public String getAnalysisPeriod() {
        return analysisPeriod;
    }

    public void setAnalysisPeriod(String analysisPeriod) {
        this.analysisPeriod = analysisPeriod;
    }

    public Double getTotalConsumption() {
        return totalConsumption;
    }

    public void setTotalConsumption(Double totalConsumption) {
        this.totalConsumption = totalConsumption;
    }

    public String getConsumptionLevel() {
        return consumptionLevel;
    }

    public void setConsumptionLevel(String consumptionLevel) {
        this.consumptionLevel = consumptionLevel;
    }

    public Double getEfficiencyScore() {
        return efficiencyScore;
    }

    public void setEfficiencyScore(Double efficiencyScore) {
        this.efficiencyScore = efficiencyScore;
    }

    public LocalDateTime getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(LocalDateTime analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}