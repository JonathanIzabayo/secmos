package com.secmos.util;

import com.secmos.entity.Device;
import com.secmos.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RecommendationEngine {

    @Autowired
    private EfficiencyScorer efficiencyScorer;

    public List<String> generateRecommendations(Device device, User user, Double monthlyKwh) {
        List<String> recommendations = new ArrayList<>();
        
        if (monthlyKwh == null) monthlyKwh = 0.0;
        
        // Get device details
        String deviceName = device.getDeviceName();
        String category = device.getCategory();
        double powerWatts = device.getPowerWatts();
        int quantity = device.getQuantity();
        double dailyAvgKwh = monthlyKwh / 30.0; // Approximate daily average
        
        // Calculate estimated monthly cost
        double estimatedMonthlyCost = monthlyKwh * 200; // Assuming 200 RWF/kWh
        
        // ============================================
        // SMART RECOMMENDATIONS BASED ON CONSUMPTION
        // ============================================
        
        // 1. HIGH CONSUMPTION DEVICES (> 100 kWh per month)
        if (monthlyKwh > 100) {
            recommendations.add(String.format(
                "⚠️ CRITICAL: Your %s consumes %.1f kWh/month (%.0f RWF). This is your HIGHEST energy consumer. Consider reducing usage by 2 hours daily to save %.0f RWF/month.",
                deviceName, monthlyKwh, estimatedMonthlyCost, estimatedMonthlyCost * 0.25
            ));
        }
        // 2. MEDIUM CONSUMPTION DEVICES (50-100 kWh per month)
        else if (monthlyKwh > 50) {
            recommendations.add(String.format(
                "⚠️ Your %s consumes %.1f kWh/month (%.0f RWF). This is a significant energy consumer. Try to reduce usage during peak hours.",
                deviceName, monthlyKwh, estimatedMonthlyCost
            ));
        }
        
        // 3. LIGHTING category specific
        if ("Lighting".equalsIgnoreCase(category)) {
            if (monthlyKwh > 30) {
                recommendations.add(String.format(
                    "💡 Your lighting consumes %.1f kWh/month. Replace all bulbs with LED (uses 75%% less energy) and install motion sensors to save up to %.0f RWF/year.",
                    monthlyKwh, estimatedMonthlyCost * 9
                ));
            } else if (monthlyKwh > 0) {
                recommendations.add("💡 Good job on lighting! Consider using natural light during daytime to save even more.");
            }
        }
        
        // 4. REFRIGERATION category specific
        if ("Refrigeration".equalsIgnoreCase(category)) {
            if (monthlyKwh > 90) {
                recommendations.add(String.format(
                    "❄️ Your refrigerator consumes %.1f kWh/month (%.0f RWF). Check door seals, clean condenser coils, and set temperature to 3-4°C to reduce consumption by 20%%.",
                    monthlyKwh, estimatedMonthlyCost
                ));
            } else if (monthlyKwh > 0) {
                recommendations.add("❄️ Your refrigerator efficiency is good. Keep it well-maintained for optimal performance.");
            }
        }
        
        // 5. HVAC / Air Conditioner specific
        if ("HVAC".equalsIgnoreCase(category) || "Air Conditioner".equalsIgnoreCase(category)) {
            if (monthlyKwh > 200) {
                recommendations.add(String.format(
                    "🌡️ Your AC consumes %.1f kWh/month (%.0f RWF). Set temperature to 24-26°C and clean filters monthly. Each degree lower increases energy use by 6-8%%.",
                    monthlyKwh, estimatedMonthlyCost
                ));
            } else if (monthlyKwh > 0) {
                recommendations.add("🌡️ Your AC usage is reasonable. Consider using a fan alongside AC to distribute cool air efficiently.");
            }
        }
        
        // 6. Water Heater specific
        if ("Water Heater".equalsIgnoreCase(category)) {
            if (monthlyKwh > 120) {
                recommendations.add(String.format(
                    "🚿 Your water heater consumes %.1f kWh/month (%.0f RWF). Reduce temperature to 50-55°C and install a timer to heat only when needed. Potential savings: 30%%.",
                    monthlyKwh, estimatedMonthlyCost
                ));
            }
        }
        
        // 7. Entertainment / TV specific
        if ("Entertainment".equalsIgnoreCase(category) || "TV".equalsIgnoreCase(category)) {
            if (monthlyKwh > 40) {
                recommendations.add(String.format(
                    "📺 Your TV/entertainment system consumes %.1f kWh/month. Unplug when not in use - standby mode still uses 5-10W. Use a smart power strip to cut power completely.",
                    monthlyKwh
                ));
            }
        }
        
        // 8. Kitchen Appliances specific
        if ("Kitchen".equalsIgnoreCase(category)) {
            if (monthlyKwh > 60) {
                recommendations.add(String.format(
                    "🍳 Your kitchen appliances consume %.1f kWh/month. Use microwave instead of oven for small meals (saves 50-70%% energy). Keep refrigerator coils clean.",
                    monthlyKwh
                ));
            }
        }
        
        // 9. Computer category specific
        if ("Computer".equalsIgnoreCase(category)) {
            if (monthlyKwh > 30) {
                recommendations.add(String.format(
                    "💻 Your computer uses %.1f kWh/month. Enable power saving mode, set monitor to turn off after 10 minutes, and unplug charger when battery is full.",
                    monthlyKwh
                ));
            }
        }
        
        // 10. EFFICIENCY SCORE based (0-100)
        double efficiencyScore = efficiencyScorer.calculateEfficiencyScore(monthlyKwh, category);
        if (efficiencyScore < 40) {
            recommendations.add(String.format(
                "⚠️ Your %s has a LOW efficiency score of %.0f/100. Consider replacing it with an ENERGY STAR certified model. Newer models use 30-50%% less energy.",
                deviceName, efficiencyScore
            ));
        } else if (efficiencyScore > 80 && monthlyKwh > 0) {
            recommendations.add(String.format(
                "✅ Great job! Your %s has an EXCELLENT efficiency score of %.0f/100. You're using this device efficiently!",
                deviceName, efficiencyScore
            ));
        }
        
        // 11. ALWAYS ON devices (running 24/7)
        if ("ON".equals(device.getStatus()) && powerWatts > 50 && dailyAvgKwh > (powerWatts * 24 / 1000)) {
            recommendations.add(String.format(
                "🔄 Your %s appears to be running continuously (24/7). This consumes approximately %.1f kWh/day. Turn off when not in use to save %.0f RWF/month.",
                deviceName, dailyAvgKwh, estimatedMonthlyCost
            ));
        }
        
        // 12. Compare with similar devices (benchmark)
        double categoryBenchmark = getCategoryBenchmark(category);
        if (monthlyKwh > categoryBenchmark * 1.2 && categoryBenchmark > 0) {
            recommendations.add(String.format(
                "📊 Your %s consumes %.0f%% more energy than average for its category. Consider usage reduction strategies.",
                deviceName, ((monthlyKwh / categoryBenchmark) - 1) * 100
            ));
        }
        
        return recommendations;
    }
    
    private double getCategoryBenchmark(String category) {
        switch (category.toLowerCase()) {
            case "refrigeration": return 90.0;
            case "lighting": return 30.0;
            case "hvac": return 200.0;
            case "air conditioner": return 200.0;
            case "entertainment": return 40.0;
            case "tv": return 40.0;
            case "kitchen": return 60.0;
            case "water heater": return 120.0;
            case "computer": return 30.0;
            default: return 50.0;
        }
    }
}