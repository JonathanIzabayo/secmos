package com.secmos.service;

import com.secmos.dto.RecommendationDto;
import com.secmos.entity.Recommendation;
import com.secmos.entity.User;
import com.secmos.repository.RecommendationRepository;
import com.secmos.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    @Autowired
    private RecommendationRepository recommendationRepository;

    public List<Recommendation> getUserActiveRecommendations(User user) {
        try {
            return recommendationRepository.findByUserAndIsDismissedFalseOrderByGeneratedAtDesc(user);
        } catch (Exception e) {
            System.out.println("Error getting active recommendations: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Recommendation> getAllUserRecommendations(User user) {
        try {
            return recommendationRepository.findAll().stream()
                    .filter(rec -> rec.getUser() != null && rec.getUser().getUserId().equals(user.getUserId()))
                    .sorted((r1, r2) -> r2.getGeneratedAt().compareTo(r1.getGeneratedAt()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("Error getting all recommendations: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Transactional
    public Recommendation createRecommendation(User user, Long deviceId, String message, String type) {
        Recommendation recommendation = new Recommendation();
        recommendation.setUser(user);
        recommendation.setMessage(message);
        recommendation.setRecommendationType(type);
        recommendation.setDismissed(false);
        recommendation.setGeneratedAt(LocalDateTime.now());
        
        return recommendationRepository.save(recommendation);
    }

    @Transactional
    public void dismissRecommendation(Long recommendationId, User user) {
        Recommendation recommendation = recommendationRepository.findById(recommendationId)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation not found"));
        
        if (!recommendation.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        recommendation.setDismissed(true);
        recommendationRepository.save(recommendation);
    }

    @Transactional
    public void dismissAllRecommendations(User user) {
        List<Recommendation> recommendations = getUserActiveRecommendations(user);
        for (Recommendation rec : recommendations) {
            rec.setDismissed(true);
        }
        recommendationRepository.saveAll(recommendations);
    }

    public List<RecommendationDto> convertToDto(List<Recommendation> recommendations) {
        if (recommendations == null) {
            return new ArrayList<>();
        }
        return recommendations.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private RecommendationDto convertToDto(Recommendation rec) {
        String deviceName = rec.getDevice() != null ? rec.getDevice().getDeviceName() : "General";
        RecommendationDto dto = new RecommendationDto();
        dto.setRecommendationId(rec.getRecommendationId());
        dto.setDeviceName(deviceName);
        dto.setMessage(rec.getMessage());
        dto.setRecommendationType(rec.getRecommendationType());
        dto.setGeneratedAt(rec.getGeneratedAt());
        dto.setDismissed(rec.isDismissed());
        return dto;
    }
}