package com.secmos.dto;

public class DashboardSummaryDto {
    
    private Double totalKwhThisMonth;
    private Double totalCostThisMonth;
    private Double predictedBill;
    private Long unreadAlertCount;
    private Integer activeDevicesCount;
    private Double efficiencyScore;
    private Double weeklyChange;

    // Default constructor
    public DashboardSummaryDto() {}

    // Constructor with all fields
    public DashboardSummaryDto(Double totalKwhThisMonth, Double totalCostThisMonth, Double predictedBill, 
                               Long unreadAlertCount, Integer activeDevicesCount, Double efficiencyScore, Double weeklyChange) {
        this.totalKwhThisMonth = totalKwhThisMonth;
        this.totalCostThisMonth = totalCostThisMonth;
        this.predictedBill = predictedBill;
        this.unreadAlertCount = unreadAlertCount;
        this.activeDevicesCount = activeDevicesCount;
        this.efficiencyScore = efficiencyScore;
        this.weeklyChange = weeklyChange;
    }

    // Getters and Setters
    public Double getTotalKwhThisMonth() {
        return totalKwhThisMonth;
    }

    public void setTotalKwhThisMonth(Double totalKwhThisMonth) {
        this.totalKwhThisMonth = totalKwhThisMonth;
    }

    public Double getTotalCostThisMonth() {
        return totalCostThisMonth;
    }

    public void setTotalCostThisMonth(Double totalCostThisMonth) {
        this.totalCostThisMonth = totalCostThisMonth;
    }

    public Double getPredictedBill() {
        return predictedBill;
    }

    public void setPredictedBill(Double predictedBill) {
        this.predictedBill = predictedBill;
    }

    public Long getUnreadAlertCount() {
        return unreadAlertCount;
    }

    public void setUnreadAlertCount(Long unreadAlertCount) {
        this.unreadAlertCount = unreadAlertCount;
    }

    public Integer getActiveDevicesCount() {
        return activeDevicesCount;
    }

    public void setActiveDevicesCount(Integer activeDevicesCount) {
        this.activeDevicesCount = activeDevicesCount;
    }

    public Double getEfficiencyScore() {
        return efficiencyScore;
    }

    public void setEfficiencyScore(Double efficiencyScore) {
        this.efficiencyScore = efficiencyScore;
    }

    public Double getWeeklyChange() {
        return weeklyChange;
    }

    public void setWeeklyChange(Double weeklyChange) {
        this.weeklyChange = weeklyChange;
    }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Double totalKwhThisMonth;
        private Double totalCostThisMonth;
        private Double predictedBill;
        private Long unreadAlertCount;
        private Integer activeDevicesCount;
        private Double efficiencyScore;
        private Double weeklyChange;

        public Builder totalKwhThisMonth(Double totalKwhThisMonth) {
            this.totalKwhThisMonth = totalKwhThisMonth;
            return this;
        }

        public Builder totalCostThisMonth(Double totalCostThisMonth) {
            this.totalCostThisMonth = totalCostThisMonth;
            return this;
        }

        public Builder predictedBill(Double predictedBill) {
            this.predictedBill = predictedBill;
            return this;
        }

        public Builder unreadAlertCount(Long unreadAlertCount) {
            this.unreadAlertCount = unreadAlertCount;
            return this;
        }

        public Builder activeDevicesCount(Integer activeDevicesCount) {
            this.activeDevicesCount = activeDevicesCount;
            return this;
        }

        public Builder efficiencyScore(Double efficiencyScore) {
            this.efficiencyScore = efficiencyScore;
            return this;
        }

        public Builder weeklyChange(Double weeklyChange) {
            this.weeklyChange = weeklyChange;
            return this;
        }

        public DashboardSummaryDto build() {
            return new DashboardSummaryDto(totalKwhThisMonth, totalCostThisMonth, predictedBill, 
                                           unreadAlertCount, activeDevicesCount, efficiencyScore, weeklyChange);
        }
    }
}