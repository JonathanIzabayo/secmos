package com.secmos.controller;

import com.secmos.entity.User;
import com.secmos.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public String viewProfile(Authentication authentication, Model model) {
        try {
            User user = userService.findByEmailOrThrow(authentication.getName());
            model.addAttribute("user", user);
            return "profile";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/dashboard?error=Unable to load profile";
        }
    }

    @PostMapping
    public String updateProfile(Authentication authentication,
                                @RequestParam("fullName") String fullName,
                                @RequestParam("email") String email,
                                RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByEmailOrThrow(authentication.getName());

            // If email is changing, make sure it is not taken by another account
            if (!user.getEmail().equalsIgnoreCase(email)) {
                User existing = userService.findByEmail(email);
                if (existing != null && !existing.getUserId().equals(user.getUserId())) {
                    redirectAttributes.addFlashAttribute("error", "That email address is already in use.");
                    return "redirect:/profile";
                }
                user.setEmail(email);
            }

            user.setFullName(fullName.trim());
            userService.update(user);

            redirectAttributes.addFlashAttribute("success", "Profile updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating profile: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(Authentication authentication,
                                 @RequestParam("currentPassword") String currentPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByEmailOrThrow(authentication.getName());

            // Validate current password
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                redirectAttributes.addFlashAttribute("passwordError", "Current password is incorrect.");
                return "redirect:/profile";
            }

            // Validate new password length
            if (newPassword.length() < 4) {
                redirectAttributes.addFlashAttribute("passwordError", "New password must be at least 4 characters.");
                return "redirect:/profile";
            }

            // Validate confirmation
            if (!newPassword.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("passwordError", "New passwords do not match.");
                return "redirect:/profile";
            }

            userService.changePassword(user.getUserId(), newPassword);
            redirectAttributes.addFlashAttribute("passwordSuccess", "Password changed successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("passwordError", "Error changing password: " + e.getMessage());
        }
        return "redirect:/profile";
    }
}