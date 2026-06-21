package com.secmos.service;

import com.secmos.entity.Device;
import com.secmos.entity.DeviceAnalysis;
import com.secmos.entity.User;
import com.secmos.repository.DeviceAnalysisRepository;
import com.secmos.util.EfficiencyScorer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeviceAnalysisService {

    @Autowired
    private DeviceAnalysisRepository deviceAnalysisRepository;

    @Autowired
    private UsageService usageService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private EfficiencyScorer efficiencyScorer;

    public List<DeviceAnalysis> getDeviceAnalytics(Device device) {
        // FIXED: Changed .toList() to .collect(Collectors.toList())
        return deviceAnalysisRepository.findAll().stream()
                .filter(a -> a.getDevice().getDeviceId().equals(device.getDeviceId()))
                .sorted((a1, a2) -> a2.getAnalysisPeriod().compareTo(a1.getAnalysisPeriod()))
                .collect(Collectors.toList());
    }

    public DeviceAnalysis getLatestAnalysis(Device device) {
        // FIXED: Changed .toList() to .collect(Collectors.toList())
        List<DeviceAnalysis> analyses = deviceAnalysisRepository.findAll().stream()
                .filter(a -> a.getDevice().getDeviceId().equals(device.getDeviceId()))
                .collect(Collectors.toList());
        
        DeviceAnalysis latest = null;
        for (DeviceAnalysis analysis : analyses) {
            if (latest == null || 
                analysis.getAnalysisPeriod().compareTo(latest.getAnalysisPeriod()) > 0) {
                latest = analysis;
            }
        }
        return latest;
    }

    public double getAverageEfficiencyScore(User user) {
        List<Device> devices = deviceService.getUserDevices(user);
        if (devices.isEmpty()) return 0.0;
        
        double totalScore = 0.0;
        int count = 0;
        
        for (Device device : devices) {
            DeviceAnalysis latest = getLatestAnalysis(device);
            if (latest != null) {
                totalScore += latest.getEfficiencyScore();
                count++;
            }
        }
        
        return count > 0 ? totalScore / count : 0.0;
    }

    public List<Device> getInefficientDevices(User user, double threshold) {
        List<Device> devices = deviceService.getUserDevices(user);
        
        // FIXED: Changed .toList() to .collect(Collectors.toList())
        return devices.stream()
                .filter(device -> {
                    DeviceAnalysis latest = getLatestAnalysis(device);
                    return latest != null && latest.getEfficiencyScore() < threshold;
                })
                .collect(Collectors.toList());
    }

    public String getEfficiencyRating(double score) {
        if (score >= 80) return "Excellent";
        if (score >= 60) return "Good";
        if (score >= 40) return "Average";
        if (score >= 20) return "Poor";
        return "Very Poor";
    }
}