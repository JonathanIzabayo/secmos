package com.secmos.util;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class EfficiencyScorer {
    
    // Category benchmarks in kWh per month
    private static final Map<String, Double> CATEGORY_BENCHMARKS = new HashMap<>();
    
    static {
        CATEGORY_BENCHMARKS.put("Refrigeration", 90.0);
        CATEGORY_BENCHMARKS.put("Lighting", 30.0);
        CATEGORY_BENCHMARKS.put("HVAC", 200.0);
        CATEGORY_BENCHMARKS.put("Air Conditioner", 200.0);
        CATEGORY_BENCHMARKS.put("Entertainment", 40.0);
        CATEGORY_BENCHMARKS.put("TV", 40.0);
        CATEGORY_BENCHMARKS.put("Kitchen", 60.0);
        CATEGORY_BENCHMARKS.put("Water Heater", 120.0);
        CATEGORY_BENCHMARKS.put("Computer", 30.0);
        CATEGORY_BENCHMARKS.put("Other", 50.0);
    }
    
    /**
     * Calculate efficiency score (0-100)
     * Lower consumption = higher score
     */
    public double calculateEfficiencyScore(double actualMonthlyKwh, String category) {
        double benchmark = CATEGORY_BENCHMARKS.getOrDefault(category, 50.0);
        if (actualMonthlyKwh >= benchmark) {
            return Math.max(0, 100 - ((actualMonthlyKwh / benchmark) * 50));
        } else {
            // If below benchmark, score between 50-100
            return 50 + (50 * (1 - (actualMonthlyKwh / benchmark)));
        }
    }
    
    /**
     * Get consumption level based on actual vs benchmark
     */
    public String getConsumptionLevel(double actualMonthlyKwh, String category) {
        double benchmark = CATEGORY_BENCHMARKS.getOrDefault(category, 50.0);
        double ratio = actualMonthlyKwh / benchmark;
        
        if (ratio <= 0.7) return "LOW";
        if (ratio <= 1.2) return "MEDIUM";
        return "HIGH";
    }
}