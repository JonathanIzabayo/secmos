package com.secmos.util;

import org.springframework.stereotype.Component;

@Component
public class EnergyCalculator {
    
    /**
     * Calculate Energy in kWh
     * Formula: kWh = (watts × hours × quantity) / 1000
     */
    public double calculateKwh(double powerWatts, double hoursUsed, int quantity) {
        double result = (powerWatts * hoursUsed * quantity) / 1000.0;
        System.out.println("🔢 CALCULATION: " + powerWatts + "W × " + hoursUsed + "h × " + quantity + " ÷ 1000 = " + result + " kWh");
        return result;
    }
    
    /**
     * Calculate Cost
     * Formula: Cost = kWh × price_per_kwh
     */
    public double calculateCost(double energyKwh, double pricePerKwh) {
        double result = energyKwh * pricePerKwh;
        System.out.println("💰 COST: " + energyKwh + " kWh × " + pricePerKwh + " RWF = " + result + " RWF");
        return result;
    }
    
    /**
     * Calculate monthly consumption from daily average
     */
    public double calculateMonthlyProjection(double dailyAverage, int daysInMonth) {
        return dailyAverage * daysInMonth;
    }
    
    /**
     * Calculate percentage change
     */
    public double calculatePercentageChange(double current, double previous) {
        if (previous == 0) return 0;
        return ((current - previous) / previous) * 100;
    }
}