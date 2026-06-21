package com.secmos.controller;

import com.secmos.entity.Alert;
import com.secmos.entity.User;
import com.secmos.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/alerts")
public class AlertController {

    @Autowired
    private AlertService alertService;

    @GetMapping
    public String listAlerts(Model model, @AuthenticationPrincipal User user) {
        List<Alert> alerts = alertService.getAllUserAlerts(user);
        long unreadCount = alertService.getUnreadCount(user);
        
        model.addAttribute("alerts", alerts);
        model.addAttribute("unreadCount", unreadCount);
        return "alerts/list";
    }

    @PostMapping("/read/{id}")
    public String markAsRead(@PathVariable Long id, 
                            @AuthenticationPrincipal User user,
                            RedirectAttributes redirectAttributes) {
        try {
            alertService.markAsRead(id, user);
            redirectAttributes.addFlashAttribute("success", "Alert marked as read");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/alerts";
    }

    @PostMapping("/read-all")
    public String markAllAsRead(@AuthenticationPrincipal User user,
                                RedirectAttributes redirectAttributes) {
        alertService.markAllAsRead(user);
        redirectAttributes.addFlashAttribute("success", "All alerts marked as read");
        return "redirect:/alerts";
    }

    @PostMapping("/delete/{id}")
    public String deleteAlert(@PathVariable Long id,
                             @AuthenticationPrincipal User user,
                             RedirectAttributes redirectAttributes) {
        try {
            alertService.deleteAlert(id, user);
            redirectAttributes.addFlashAttribute("success", "Alert deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/alerts";
    }
}