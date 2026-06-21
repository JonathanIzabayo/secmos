package com.secmos.controller;

import com.secmos.dto.DeviceDto;
import com.secmos.entity.Device;
import com.secmos.entity.User;
import com.secmos.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/devices")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @GetMapping
    public String listDevices(Model model, @AuthenticationPrincipal User user) {
        List<Device> devices = deviceService.getUserDevices(user);
        model.addAttribute("devices", devices);
        return "devices/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("device", new DeviceDto());
        model.addAttribute("categories", getCategories());
        model.addAttribute("statuses", new String[]{"ON", "OFF", "STANDBY"});
        return "devices/add";
    }

    @PostMapping("/add")
    public String addDevice(@Valid @ModelAttribute("device") DeviceDto deviceDto,
                            BindingResult result,
                            @AuthenticationPrincipal User user,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "devices/add";
        }
        
        try {
            deviceService.addDevice(deviceDto, user);
            redirectAttributes.addFlashAttribute("success", "Device added successfully!");
            return "redirect:/devices";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding device: " + e.getMessage());
            return "redirect:/devices/add";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, @AuthenticationPrincipal User user) {
        try {
            Device device = deviceService.getDeviceById(id, user);
            DeviceDto deviceDto = new DeviceDto();
            deviceDto.setDeviceId(device.getDeviceId());
            deviceDto.setDeviceName(device.getDeviceName());
            deviceDto.setCategory(device.getCategory());
            deviceDto.setPowerWatts(device.getPowerWatts());
            deviceDto.setQuantity(device.getQuantity());
            // FIXED: If status is String, just set it directly (no .name() needed)
            deviceDto.setStatus(device.getStatus());
            
            model.addAttribute("device", deviceDto);
            model.addAttribute("categories", getCategories());
            model.addAttribute("statuses", new String[]{"ON", "OFF", "STANDBY"});
            return "devices/edit";
        } catch (Exception e) {
            return "redirect:/devices?error=Device not found";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateDevice(@PathVariable Long id,
                               @Valid @ModelAttribute("device") DeviceDto deviceDto,
                               BindingResult result,
                               @AuthenticationPrincipal User user,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "devices/edit";
        }
        
        try {
            deviceService.updateDevice(id, deviceDto, user);
            redirectAttributes.addFlashAttribute("success", "Device updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating device: " + e.getMessage());
        }
        return "redirect:/devices";
    }

    @PostMapping("/deactivate/{id}")
    public String deactivateDevice(@PathVariable Long id, 
                                   @AuthenticationPrincipal User user,
                                   RedirectAttributes redirectAttributes) {
        try {
            deviceService.deactivateDevice(id, user);
            redirectAttributes.addFlashAttribute("success", "Device deactivated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deactivating device: " + e.getMessage());
        }
        return "redirect:/devices";
    }

    @PostMapping("/activate/{id}")
    public String activateDevice(@PathVariable Long id, 
                                 @AuthenticationPrincipal User user,
                                 RedirectAttributes redirectAttributes) {
        try {
            deviceService.activateDevice(id, user);
            redirectAttributes.addFlashAttribute("success", "Device activated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error activating device: " + e.getMessage());
        }
        return "redirect:/devices";
    }

    @PostMapping("/delete/{id}")
    public String deleteDevice(@PathVariable Long id, 
                               @AuthenticationPrincipal User user,
                               RedirectAttributes redirectAttributes) {
        try {
            deviceService.deleteDevice(id, user);
            redirectAttributes.addFlashAttribute("success", "Device deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting device: " + e.getMessage());
        }
        return "redirect:/devices";
    }

    private String[] getCategories() {
        return new String[]{"Lighting", "Refrigeration", "HVAC", "Air Conditioner", 
                           "Entertainment", "TV", "Kitchen", "Water Heater", 
                           "Computer", "Other"};
    }
}