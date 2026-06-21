package com.secmos.controller;

import com.secmos.dto.DashboardSummaryDto;
import com.secmos.entity.User;
import com.secmos.service.DashboardService;
import com.secmos.service.DeviceService;
import com.secmos.service.AlertService;
import com.secmos.service.MLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private AlertService alertService;
    
    @Autowired
    private MLService mlService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal User user) {
        DashboardSummaryDto summary = dashboardService.getDashboardSummary(user);
        
        model.addAttribute("userName", user.getFullName());
        model.addAttribute("totalKwh", summary.getTotalKwhThisMonth());
        model.addAttribute("totalCost", summary.getTotalCostThisMonth());
        model.addAttribute("predictedBill", summary.getPredictedBill());
        model.addAttribute("alertCount", summary.getUnreadAlertCount());
        model.addAttribute("devicesCount", summary.getActiveDevicesCount());
        model.addAttribute("weeklyChange", summary.getWeeklyChange());
        model.addAttribute("devices", deviceService.getUserDevices(user));
        model.addAttribute("recentAlerts", alertService.getUserAlerts(user));
        
        return "dashboard";
    }
    
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}