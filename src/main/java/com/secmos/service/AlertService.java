package com.secmos.service;

import com.secmos.dto.AlertDto;
import com.secmos.entity.Alert;
import com.secmos.entity.User;
import com.secmos.repository.AlertRepository;
import com.secmos.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlertService {

    @Autowired
    private AlertRepository alertRepository;

    public List<Alert> getUserAlerts(User user) {
        return alertRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
    }

    public List<Alert> getAllUserAlerts(User user) {
        return alertRepository.findAll().stream()
                .filter(alert -> alert.getUser().getUserId().equals(user.getUserId()))
                .sorted((a1, a2) -> a2.getCreatedAt().compareTo(a1.getCreatedAt()))
                .collect(Collectors.toList());
    }

    public long getUnreadCount(User user) {
        return alertRepository.countByUserAndIsReadFalse(user);
    }

    @Transactional
    public Alert createAlert(User user, String message, String severity) {
        Alert alert = new Alert();
        alert.setUser(user);
        alert.setAlertMessage(message);
        alert.setSeverity(severity);
        alert.setRead(false);
        
        return alertRepository.save(alert);
    }

    @Transactional
    public void markAsRead(Long alertId, User user) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found"));
        
        if (!alert.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        alert.setRead(true);
        alertRepository.save(alert);
    }

    @Transactional
    public void markAllAsRead(User user) {
        List<Alert> alerts = getUserAlerts(user);
        for (Alert alert : alerts) {
            alert.setRead(true);
        }
        alertRepository.saveAll(alerts);
    }

    @Transactional
    public void deleteAlert(Long alertId, User user) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found"));
        
        if (!alert.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        alertRepository.delete(alert);
    }

    public List<AlertDto> convertToDto(List<Alert> alerts) {
        return alerts.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private AlertDto convertToDto(Alert alert) {
        return new AlertDto(
            alert.getAlertId(),
            alert.getAlertMessage(),
            alert.getSeverity(),
            alert.getCreatedAt(),
            alert.isRead()
        );
    }
}