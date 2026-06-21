package com.secmos.controller;

import com.secmos.dto.UsageDto;
import com.secmos.entity.Device;
import com.secmos.entity.User;
import com.secmos.entity.UsageRecord;
import com.secmos.service.DeviceService;
import com.secmos.service.UsageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/usage")
public class UsageController {

    @Autowired
    private UsageService usageService;

    @Autowired
    private DeviceService deviceService;

    @GetMapping("/log")
    public String showLogForm(Model model, @AuthenticationPrincipal User user) {
        System.out.println("=== SHOW LOG FORM ===");
        System.out.println("User: " + user.getEmail());
        
        List<Device> devices = deviceService.getUserDevices(user);
        System.out.println("Found " + devices.size() + " devices for this user");
        
        for (Device d : devices) {
            System.out.println("  - Device ID: " + d.getDeviceId() + ", Name: " + d.getDeviceName());
        }
        
        if (devices.isEmpty()) {
            model.addAttribute("error", "Please add a device before logging usage.");
            return "redirect:/devices/add";
        }
        
        UsageDto usageDto = new UsageDto();
        usageDto.setUsageDate(LocalDate.now());
        
        model.addAttribute("usage", usageDto);
        model.addAttribute("devices", devices);
        return "usage/log";
    }

    @PostMapping("/log")
    public String logUsage(@Valid @ModelAttribute("usage") UsageDto usageDto,
                           BindingResult result,
                           @AuthenticationPrincipal User user,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        
        System.out.println("=== POST LOG USAGE ===");
        System.out.println("User: " + user.getEmail());
        System.out.println("Device ID from form: " + usageDto.getDeviceId());
        System.out.println("Usage Date: " + usageDto.getUsageDate());
        System.out.println("Hours Used: " + usageDto.getHoursUsed());
        
        if (result.hasErrors()) {
            System.out.println("Validation errors: " + result.getAllErrors());
            model.addAttribute("devices", deviceService.getUserDevices(user));
            return "usage/log";
        }
        
        if (usageDto.getDeviceId() == null) {
            System.out.println("ERROR: Device ID is null!");
            redirectAttributes.addFlashAttribute("error", "Please select a device");
            return "redirect:/usage/log";
        }
        
        try {
            UsageRecord saved = usageService.logUsage(usageDto, user);
            System.out.println("SUCCESS: Usage saved with ID: " + saved.getUsageId());
            System.out.println("  Energy: " + saved.getEnergyKwh() + " kWh");
            System.out.println("  Cost: " + saved.getEstimatedCost() + " RWF");
            redirectAttributes.addFlashAttribute("success", "Usage logged successfully! (" + saved.getEnergyKwh() + " kWh, " + saved.getEstimatedCost() + " RWF)");
            return "redirect:/dashboard";
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error logging usage: " + e.getMessage());
            return "redirect:/usage/log";
        }
    }

    @GetMapping("/history")
    public String viewHistory(Model model, 
                             @AuthenticationPrincipal User user,
                             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        List<Device> devices = deviceService.getUserDevices(user);
        Double totalKwh = usageService.getTotalEnergy(user, startDate, endDate);
        Double totalCost = usageService.getTotalCost(user, startDate, endDate);
        Double dailyAverage = usageService.getDailyAverage(user, startDate, endDate);
        
        model.addAttribute("devices", devices);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("totalKwh", totalKwh != null ? totalKwh : 0.0);
        model.addAttribute("totalCost", totalCost != null ? totalCost : 0.0);
        model.addAttribute("dailyAverage", dailyAverage != null ? dailyAverage : 0.0);
        
        return "usage/history";
    }

    @GetMapping("/device/{deviceId}")
    public String viewDeviceUsage(@PathVariable Long deviceId,
                                  @AuthenticationPrincipal User user,
                                  Model model,
                                  @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                  @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        try {
            Device device = deviceService.getDeviceById(deviceId, user);
            List<UsageRecord> usageRecords = usageService.getDeviceUsageHistory(deviceId, user, startDate, endDate);
            
            if (usageRecords == null) {
                usageRecords = new ArrayList<>();
            }
            
            model.addAttribute("device", device);
            model.addAttribute("usageRecords", usageRecords);
            model.addAttribute("startDate", startDate);
            model.addAttribute("endDate", endDate);
            return "usage/device-history";
        } catch (Exception e) {
            return "redirect:/usage/history?error=Device not found";
        }
    }
}