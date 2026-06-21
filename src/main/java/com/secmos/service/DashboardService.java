package com.secmos.service;

import com.secmos.dto.DashboardSummaryDto;
import com.secmos.dto.ChartDataDto;
import com.secmos.entity.User;
import com.secmos.entity.UsageRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private UsageService usageService;

    @Autowired
    private AlertService alertService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private IntelligenceService intelligenceService;

    public DashboardSummaryDto getDashboardSummary(User user) {
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);
        
        Double totalKwh = usageService.getTotalEnergy(user, monthStart, now);
        Double totalCost = usageService.getTotalCost(user, monthStart, now);
        Double predictedBill = intelligenceService.getCurrentPrediction(user);
        Long unreadAlertCount = alertService.getUnreadCount(user);
        Integer activeDevicesCount = (int) deviceService.getUserDevicesCount(user);
        
        // Calculate weekly change
        double weeklyChange = 0.0;
        LocalDate weekStart = now.minusDays(7);
        Double thisWeekKwh = usageService.getTotalEnergy(user, weekStart, now);
        Double lastWeekKwh = usageService.getTotalEnergy(user, weekStart.minusDays(7), weekStart.minusDays(1));
        
        if (lastWeekKwh != null && lastWeekKwh > 0 && thisWeekKwh != null) {
            weeklyChange = ((thisWeekKwh - lastWeekKwh) / lastWeekKwh) * 100;
        }
        
        // Create DTO using setters
        DashboardSummaryDto dto = new DashboardSummaryDto();
        dto.setTotalKwhThisMonth(totalKwh != null ? totalKwh : 0.0);
        dto.setTotalCostThisMonth(totalCost != null ? totalCost : 0.0);
        dto.setPredictedBill(predictedBill != null ? predictedBill : 0.0);
        dto.setUnreadAlertCount(unreadAlertCount != null ? unreadAlertCount : 0L);
        dto.setActiveDevicesCount(activeDevicesCount != null ? activeDevicesCount : 0);
        dto.setWeeklyChange(weeklyChange);
        dto.setEfficiencyScore(0.0);
        
        return dto;
    }

    public ChartDataDto getConsumptionTrend(User user, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        
        List<UsageRecord> records = usageService.getUserUsage(user, startDate, endDate);
        
        Map<LocalDate, Double> dailyTotals = new HashMap<>();
        for (UsageRecord record : records) {
            LocalDate date = record.getUsageDate();
            Double current = dailyTotals.getOrDefault(date, 0.0);
            dailyTotals.put(date, current + record.getEnergyKwh());
        }
        
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            labels.add(date.toString());
            Double value = dailyTotals.get(date);
            values.add(value != null ? value : 0.0);
        }
        
        ChartDataDto chartData = new ChartDataDto();
        chartData.setLabels(labels);
        chartData.setValues(values);
        chartData.setSecondaryValues(null);
        
        return chartData;
    }

    public ChartDataDto getDeviceRankingChart(User user) {
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);
        
        Map<String, Double> ranking = usageService.getDeviceRanking(user, monthStart, now);
        
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        
        int count = 0;
        for (Map.Entry<String, Double> entry : ranking.entrySet()) {
            if (count >= 10) break;
            labels.add(entry.getKey());
            values.add(entry.getValue());
            count++;
        }
        
        ChartDataDto chartData = new ChartDataDto();
        chartData.setLabels(labels);
        chartData.setValues(values);
        chartData.setSecondaryValues(null);
        
        return chartData;
    }

    public ChartDataDto getCategoryBreakdownChart(User user) {
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);
        
        Map<String, Double> breakdown = usageService.getCategoryBreakdown(user, monthStart, now);
        
        List<String> labels = new ArrayList<>(breakdown.keySet());
        List<Double> values = new ArrayList<>(breakdown.values());
        
        ChartDataDto chartData = new ChartDataDto();
        chartData.setLabels(labels);
        chartData.setValues(values);
        chartData.setSecondaryValues(null);
        
        return chartData;
    }
}