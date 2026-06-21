package com.secmos.controller;

import com.secmos.dto.ChartDataDto;
import com.secmos.entity.User;
import com.secmos.service.DashboardService;
import com.secmos.service.UsageService;
import com.secmos.service.MLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UsageService usageService;
    
    @Autowired
    private MLService mlService;

    @GetMapping("/dashboard/trend")
    public ChartDataDto getTrendData(@AuthenticationPrincipal User user,
                                     @RequestParam(defaultValue = "30") int days) {
        try {
            return dashboardService.getConsumptionTrend(user, days);
        } catch (Exception e) {
            ChartDataDto empty = new ChartDataDto();
            empty.setLabels(new ArrayList<>());
            empty.setValues(new ArrayList<>());
            return empty;
        }
    }

    @GetMapping("/dashboard/ranking")
    public ChartDataDto getDeviceRanking(@AuthenticationPrincipal User user) {
        try {
            return dashboardService.getDeviceRankingChart(user);
        } catch (Exception e) {
            ChartDataDto empty = new ChartDataDto();
            empty.setLabels(new ArrayList<>());
            empty.setValues(new ArrayList<>());
            return empty;
        }
    }

    @GetMapping("/dashboard/categories")
    public ChartDataDto getCategoryBreakdown(@AuthenticationPrincipal User user) {
        try {
            return dashboardService.getCategoryBreakdownChart(user);
        } catch (Exception e) {
            ChartDataDto empty = new ChartDataDto();
            empty.setLabels(new ArrayList<>());
            empty.setValues(new ArrayList<>());
            return empty;
        }
    }

    @GetMapping("/dashboard/summary")
    public Map<String, Object> getSummary(@AuthenticationPrincipal User user) {
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);
        
        Map<String, Object> summary = new HashMap<>();
        try {
            summary.put("totalKwh", usageService.getTotalEnergy(user, monthStart, now));
            summary.put("totalCost", usageService.getTotalCost(user, monthStart, now));
            summary.put("dailyAverage", usageService.getDailyAverage(user, monthStart, now));
        } catch (Exception e) {
            summary.put("totalKwh", 0.0);
            summary.put("totalCost", 0.0);
            summary.put("dailyAverage", 0.0);
        }
        return summary;
    }

    @GetMapping("/usage/today")
    public Map<String, Object> getTodayUsage(@AuthenticationPrincipal User user) {
        LocalDate today = LocalDate.now();
        
        Map<String, Object> todayUsage = new HashMap<>();
        try {
            todayUsage.put("date", today);
            todayUsage.put("totalKwh", usageService.getTotalEnergy(user, today, today));
            todayUsage.put("totalCost", usageService.getTotalCost(user, today, today));
        } catch (Exception e) {
            todayUsage.put("date", today);
            todayUsage.put("totalKwh", 0.0);
            todayUsage.put("totalCost", 0.0);
        }
        return todayUsage;
    }
    
    // ML Insights API for modal popup
    @GetMapping("/ml/insights")
    @ResponseBody
    public Map<String, Object> getMLInsights(@AuthenticationPrincipal User user) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Map<String, Object> prediction = mlService.getBillPrediction(user.getUserId());
            Map<String, Object> analysis = mlService.getUsageAnalysis(user.getUserId());
            
            result.put("success", true);
            result.put("prediction", prediction);
            result.put("analysis", analysis);
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }
    
    // ML Recommendations API
    @GetMapping("/ml/recommendations")
    @ResponseBody
    public Map<String, Object> getMLRecommendations(@AuthenticationPrincipal User user) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Map<String, Object> recommendations = mlService.getSmartRecommendations(user.getUserId());
            
            result.put("success", true);
            result.put("recommendations", recommendations);
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }
}