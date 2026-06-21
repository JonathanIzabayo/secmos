package com.secmos.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AnomalyDetector {
    
    @Value("${secmos.anomaly.threshold:30}")
    private int thresholdPercent;
    
    /**
     * Check if consumption is anomalous compared to baseline
     * Returns true if consumption > baseline * (1 + threshold%)
     */
    public boolean isAnomaly(double todayConsumption, double baselineAverage) {
        if (baselineAverage == 0) return false;
        double threshold = baselineAverage * (1 + thresholdPercent / 100.0);
        return todayConsumption > threshold;
    }
    
    /**
     * Get severity level based on how much above baseline
     */
    public String getSeverity(double todayConsumption, double baselineAverage) {
        if (baselineAverage == 0) return "LOW";
        double ratio = todayConsumption / baselineAverage;
        
        if (ratio >= 1.5) return "HIGH";
        if (ratio >= 1.3) return "MEDIUM";
        return "LOW";
    }
    
    /**
     * Calculate percentage above baseline
     */
    public double getPercentAbove(double todayConsumption, double baselineAverage) {
        if (baselineAverage == 0) return 0;
        return ((todayConsumption - baselineAverage) / baselineAverage) * 100;
    }
}