package com.secmos.controller;

import com.secmos.entity.Recommendation;
import com.secmos.entity.User;
import com.secmos.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping
    public String listRecommendations(Model model, @AuthenticationPrincipal User user) {
        List<Recommendation> recommendations = recommendationService.getUserActiveRecommendations(user);
        List<Recommendation> allRecommendations = recommendationService.getAllUserRecommendations(user);
        
        model.addAttribute("activeRecommendations", recommendations);
        model.addAttribute("allRecommendations", allRecommendations);
        model.addAttribute("activeCount", recommendations.size());
        return "recommendations/list";
    }

    @PostMapping("/dismiss/{id}")
    public String dismissRecommendation(@PathVariable Long id,
                                        @AuthenticationPrincipal User user,
                                        RedirectAttributes redirectAttributes) {
        try {
            recommendationService.dismissRecommendation(id, user);
            redirectAttributes.addFlashAttribute("success", "Recommendation dismissed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/recommendations";
    }

    @PostMapping("/dismiss-all")
    public String dismissAllRecommendations(@AuthenticationPrincipal User user,
                                            RedirectAttributes redirectAttributes) {
        recommendationService.dismissAllRecommendations(user);
        redirectAttributes.addFlashAttribute("success", "All recommendations dismissed");
        return "redirect:/recommendations";
    }
}