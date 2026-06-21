package com.secmos.service;

import com.secmos.entity.*;
import com.secmos.repository.*;
import com.secmos.util.AnomalyDetector;
import com.secmos.util.RecommendationEngine;
import com.secmos.util.EfficiencyScorer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class IntelligenceService {

    @Autowired
    private UsageRecordRepository usageRecordRepository;

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private BillPredictionRepository billPredictionRepository;

    @Autowired
    private DeviceAnalysisRepository deviceAnalysisRepository;

    @Autowired
    private RecommendationRepository recommendationRepository;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private AlertService alertService;

    @Autowired
    private RecommendationEngine recommendationEngine;

    @Autowired
    private AnomalyDetector anomalyDetector;

    @Autowired
    private EfficiencyScorer efficiencyScorer;

    @Transactional
    public void checkAnomalyAndGenerateAlerts(User user) {
        LocalDate today = LocalDate.now();
        Double todayTotal = usageRecordRepository.sumEnergyByUserAndDateRange(user, today, today);
        
        if (todayTotal == null || todayTotal == 0) return;

        LocalDate start = today.minusDays(7);
        LocalDate end = today.minusDays(1);
        Double avgLast7 = usageRecordRepository.sumEnergyByUserAndDateRange(user, start, end);
        
        if (avgLast7 == null || avgLast7 == 0) return;

        if (anomalyDetector.isAnomaly(todayTotal, avgLast7)) {
            String severity = anomalyDetector.getSeverity(todayTotal, avgLast7);
            double percentAbove = anomalyDetector.getPercentAbove(todayTotal, avgLast7);
            
            String message = String.format(
                "⚠️ Anomaly detected: Today's consumption (%.2f kWh) is %.1f%% above your 7-day average (%.2f kWh).",
                todayTotal, percentAbove, avgLast7
            );
            
            alertService.createAlert(user, message, severity);
        }
    }

    @Transactional
    public void updateBillPrediction(User user) {
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);
        
        Double costSoFar = usageRecordRepository.sumCostByUserAndDateRange(user, monthStart, now);
        if (costSoFar == null) costSoFar = 0.0;
        
        int daysElapsed = now.getDayOfMonth();
        int daysInMonth = now.lengthOfMonth();
        
        double predictedAmount = daysElapsed == 0 ? 0 : (costSoFar / daysElapsed) * daysInMonth;
        
        String monthKey = now.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        
        BillPrediction prediction = billPredictionRepository
            .findByUserAndPredictionMonth(user, monthKey)
            .orElse(new BillPrediction());
        
        prediction.setUser(user);
        prediction.setPredictionMonth(monthKey);
        prediction.setPredictedAmount(predictedAmount);
        prediction.setGeneratedAt(java.time.LocalDateTime.now());
        
        billPredictionRepository.save(prediction);
    }

    public Double getCurrentPrediction(User user) {
        String monthKey = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        BillPrediction prediction = billPredictionRepository
            .findByUserAndPredictionMonth(user, monthKey)
            .orElse(null);
        
        if (prediction != null) {
            return prediction.getPredictedAmount();
        }
        return 0.0;
    }

    @Transactional
    public void generateDailyRecommendations(User user) {
        System.out.println("=== GENERATING SMART RECOMMENDATIONS ===");
        System.out.println("User: " + user.getEmail());
        
        List<Device> devices = deviceService.getUserDevices(user);
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);
        LocalDate monthEnd = now.withDayOfMonth(now.lengthOfMonth());
        
        System.out.println("Found " + devices.size() + " devices");
        System.out.println("Analysis period: " + monthStart + " to " + monthEnd);
        
        // Clear old active recommendations (optional - only if you want fresh ones)
        List<Recommendation> oldActive = recommendationRepository.findByUserAndIsDismissedFalseOrderByGeneratedAtDesc(user);
        System.out.println("Clearing " + oldActive.size() + " old active recommendations");
        for (Recommendation old : oldActive) {
            old.setDismissed(true);
        }
        recommendationRepository.saveAll(oldActive);
        
        int recommendationsGenerated = 0;
        
        for (Device device : devices) {
            // Get monthly consumption for this specific device
            Double monthlyKwh = usageRecordRepository.sumEnergyByDeviceAndDateRange(device, monthStart, monthEnd);
            
            if (monthlyKwh == null || monthlyKwh == 0.0) {
                System.out.println("No usage data for device: " + device.getDeviceName() + " - skipping");
                continue;
            }
            
            System.out.println("Generating recommendations for: " + device.getDeviceName() + " - " + String.format("%.2f", monthlyKwh) + " kWh/month");
            
            // Generate smart recommendations based on actual consumption
            List<String> recommendations = recommendationEngine.generateRecommendations(device, user, monthlyKwh);
            
            for (String rec : recommendations) {
                // Check if similar recommendation already exists and not dismissed
                boolean exists = recommendationRepository.findAll().stream()
                    .anyMatch(r -> r.getUser().getUserId().equals(user.getUserId())
                        && r.getMessage().equals(rec)
                        && !r.isDismissed());
                
                if (!exists) {
                    Recommendation recommendation = new Recommendation();
                    recommendation.setUser(user);
                    recommendation.setDevice(device);
                    recommendation.setMessage(rec);
                    recommendation.setRecommendationType(getRecommendationType(rec));
                    recommendation.setDismissed(false);
                    recommendation.setGeneratedAt(java.time.LocalDateTime.now());
                    recommendationRepository.save(recommendation);
                    recommendationsGenerated++;
                    System.out.println("  ✓ Saved: " + rec.substring(0, Math.min(80, rec.length())) + "...");
                }
            }
        }
        
        System.out.println("=== RECOMMENDATIONS GENERATED: " + recommendationsGenerated + " new recommendations ===");
    }

    private String getRecommendationType(String message) {
        if (message.contains("CRITICAL") || message.contains("HIGHEST")) return "WARNING";
        if (message.contains("Good job") || message.contains("excellent") || message.contains("Great")) return "SUCCESS";
        if (message.contains("replace") || message.contains("upgrade") || message.contains("Replace")) return "UPGRADE";
        if (message.contains("Check") || message.contains("clean") || message.contains("maintenance")) return "MAINTENANCE";
        return "SAVING_TIP";
    }

    @Transactional
    public void runFullIntelligenceForUser(User user) {
        System.out.println("=========================================");
        System.out.println("RUNNING FULL INTELLIGENCE FOR USER: " + user.getEmail());
        System.out.println("=========================================");
        
        checkAnomalyAndGenerateAlerts(user);
        updateBillPrediction(user);
        generateDailyRecommendations(user);
        updateDeviceAnalysis(user);
        
        System.out.println("=========================================");
        System.out.println("INTELLIGENCE COMPLETED FOR USER: " + user.getEmail());
        System.out.println("=========================================");
    }

    @Transactional
    public void updateDeviceAnalysis(User user) {
        LocalDate now = LocalDate.now();
        String period = now.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        LocalDate monthStart = now.withDayOfMonth(1);
        LocalDate monthEnd = now.withDayOfMonth(now.lengthOfMonth());
        
        List<Device> devices = deviceService.getUserDevices(user);
        
        for (Device device : devices) {
            Double monthlyKwh = usageRecordRepository.sumEnergyByDeviceAndDateRange(device, monthStart, monthEnd);
            if (monthlyKwh == null) monthlyKwh = 0.0;
            
            double efficiencyScore = efficiencyScorer.calculateEfficiencyScore(monthlyKwh, device.getCategory());
            String consumptionLevel = efficiencyScorer.getConsumptionLevel(monthlyKwh, device.getCategory());
            
            DeviceAnalysis analysis = deviceAnalysisRepository
                .findByDeviceAndAnalysisPeriod(device, period)
                .orElse(new DeviceAnalysis());
            
            analysis.setDevice(device);
            analysis.setAnalysisPeriod(period);
            analysis.setTotalConsumption(monthlyKwh);
            analysis.setConsumptionLevel(consumptionLevel);
            analysis.setEfficiencyScore(efficiencyScore);
            analysis.setAnalyzedAt(java.time.LocalDateTime.now());
            
            deviceAnalysisRepository.save(analysis);
        }
    }
}