package com.secmos.service;

import com.secmos.dto.UsageDto;
import com.secmos.entity.*;
import com.secmos.repository.UsageRecordRepository;
import com.secmos.repository.DeviceRepository;
import com.secmos.util.EnergyCalculator;
import com.secmos.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class UsageService {

    @Autowired
    private UsageRecordRepository usageRecordRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private TariffService tariffService;

    @Autowired
    private IntelligenceService intelligenceService;

    @Autowired
    private EnergyCalculator energyCalculator;

    @Transactional
    public UsageRecord logUsage(UsageDto usageDto, User user) {
        System.out.println("=========================================");
        System.out.println("📊 LOGGING USAGE");
        System.out.println("=========================================");
        System.out.println("User ID: " + user.getUserId());
        System.out.println("Device ID from DTO: " + usageDto.getDeviceId());
        
        // Get device
        Device device = deviceRepository.findById(usageDto.getDeviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with ID: " + usageDto.getDeviceId()));
        
        System.out.println("Device Name: " + device.getDeviceName());
        System.out.println("Device Power: " + device.getPowerWatts() + "W");
        System.out.println("Device Quantity: " + device.getQuantity());
        System.out.println("Hours Used: " + usageDto.getHoursUsed());
        System.out.println("Usage Date: " + usageDto.getUsageDate());
        
        // Verify ownership
        if (!device.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("You can only log usage for your own devices. Device owner ID: " + device.getUser().getUserId() + ", Your ID: " + user.getUserId());
        }

        // Get current tariff
        Tariff currentTariff = tariffService.getCurrentTariff();
        System.out.println("Current Tariff: " + currentTariff.getPricePerKwh() + " RWF/kWh");
        
        // Calculate energy in kWh
        double energyKwh = (device.getPowerWatts() * usageDto.getHoursUsed() * device.getQuantity()) / 1000.0;
        System.out.println("Calculated Energy: " + energyKwh + " kWh");
        
        // Calculate cost
        double cost = energyKwh * currentTariff.getPricePerKwh();
        System.out.println("Calculated Cost: " + cost + " RWF");

        // Check if usage already exists for this date
        UsageRecord existingRecord = usageRecordRepository
            .findByDeviceAndUsageDate(device, usageDto.getUsageDate())
            .orElse(null);

        UsageRecord savedRecord;
        
        if (existingRecord != null) {
            // Update existing record
            existingRecord.setHoursUsed(usageDto.getHoursUsed());
            existingRecord.setEnergyKwh(energyKwh);
            existingRecord.setEstimatedCost(cost);
            existingRecord.setTariff(currentTariff);
            savedRecord = usageRecordRepository.save(existingRecord);
            System.out.println("Updated existing record for date: " + usageDto.getUsageDate());
        } else {
            // Create new record
            UsageRecord record = new UsageRecord();
            record.setDevice(device);
            record.setUsageDate(usageDto.getUsageDate());
            record.setHoursUsed(usageDto.getHoursUsed());
            record.setEnergyKwh(energyKwh);
            record.setEstimatedCost(cost);
            record.setTariff(currentTariff);
            savedRecord = usageRecordRepository.save(record);
            System.out.println("Created new record for date: " + usageDto.getUsageDate());
        }
        
        System.out.println("Saved! Record ID: " + savedRecord.getUsageId());
        System.out.println("Final Energy kWh: " + savedRecord.getEnergyKwh());
        System.out.println("Final Cost: " + savedRecord.getEstimatedCost());
        System.out.println("=========================================");
        
        // Trigger intelligence after new log
        try {
            intelligenceService.checkAnomalyAndGenerateAlerts(user);
            intelligenceService.updateBillPrediction(user);
        } catch (Exception e) {
            System.out.println("Warning: Intelligence trigger failed - " + e.getMessage());
        }
        
        return savedRecord;
    }

    public List<UsageRecord> getUserUsage(User user, LocalDate startDate, LocalDate endDate) {
        return usageRecordRepository.findByDevice_UserAndUsageDateBetweenOrderByUsageDateAsc(user, startDate, endDate);
    }

    public Double getTotalEnergy(User user, LocalDate startDate, LocalDate endDate) {
        Double total = usageRecordRepository.sumEnergyByUserAndDateRange(user, startDate, endDate);
        System.out.println("📊 Total Energy for " + user.getEmail() + ": " + total + " kWh");
        return total != null ? total : 0.0;
    }

    public Double getTotalCost(User user, LocalDate startDate, LocalDate endDate) {
        Double total = usageRecordRepository.sumCostByUserAndDateRange(user, startDate, endDate);
        System.out.println("📊 Total Cost for " + user.getEmail() + ": " + total + " RWF");
        return total != null ? total : 0.0;
    }

    public Double getDailyAverage(User user, LocalDate startDate, LocalDate endDate) {
        Double total = getTotalEnergy(user, startDate, endDate);
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return days > 0 ? total / days : 0.0;
    }

    public Map<String, Double> getDeviceRanking(User user, LocalDate startDate, LocalDate endDate) {
        List<UsageRecord> records = getUserUsage(user, startDate, endDate);
        
        Map<String, Double> deviceConsumption = new HashMap<>();
        for (UsageRecord record : records) {
            String deviceName = record.getDevice().getDeviceName();
            deviceConsumption.put(deviceName, 
                deviceConsumption.getOrDefault(deviceName, 0.0) + record.getEnergyKwh());
        }
        
        return deviceConsumption.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(
                    Map.Entry::getKey, 
                    Map.Entry::getValue, 
                    (e1, e2) -> e1, 
                    java.util.LinkedHashMap::new
                ));
    }

    public Map<String, Double> getCategoryBreakdown(User user, LocalDate startDate, LocalDate endDate) {
        List<UsageRecord> records = getUserUsage(user, startDate, endDate);
        
        Map<String, Double> categoryConsumption = new HashMap<>();
        for (UsageRecord record : records) {
            String category = record.getDevice().getCategory();
            categoryConsumption.put(category, 
                categoryConsumption.getOrDefault(category, 0.0) + record.getEnergyKwh());
        }
        
        return categoryConsumption;
    }

    public List<UsageRecord> getDeviceUsageHistory(Long deviceId, User user, LocalDate startDate, LocalDate endDate) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));
        
        if (!device.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        return usageRecordRepository.findByDevice_UserAndUsageDateBetweenOrderByUsageDateAsc(user, startDate, endDate)
                .stream()
                .filter(record -> record.getDevice().getDeviceId().equals(deviceId))
                .collect(Collectors.toList());
    }
}