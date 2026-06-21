package com.secmos.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class MLService {
    
    @Value("${ml.service.url:http://localhost:5000}")
    private String mlServiceUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    public Map<String, Object> getBillPrediction(Long userId) {
        try {
            String url = mlServiceUrl + "/api/predict/bill";
            Map<String, Object> request = new HashMap<>();
            request.put("user_id", userId);
            request.put("days", 30);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            
            @SuppressWarnings("unchecked")
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            return response.getBody();
        } catch (Exception e) {
            System.out.println("ML Prediction error: " + e.getMessage());
            return null;
        }
    }
    
    public Map<String, Object> getUsageAnalysis(Long userId) {
        try {
            String url = mlServiceUrl + "/api/analyze/usage";
            Map<String, Object> request = new HashMap<>();
            request.put("user_id", userId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            
            @SuppressWarnings("unchecked")
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            return response.getBody();
        } catch (Exception e) {
            System.out.println("ML Analysis error: " + e.getMessage());
            return null;
        }
    }
    
    public Map<String, Object> detectAnomalies(Long userId) {
        try {
            String url = mlServiceUrl + "/api/detect/anomalies";
            Map<String, Object> request = new HashMap<>();
            request.put("user_id", userId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            
            @SuppressWarnings("unchecked")
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            return response.getBody();
        } catch (Exception e) {
            System.out.println("ML Anomaly error: " + e.getMessage());
            return null;
        }
    }
    
    public Map<String, Object> getSmartRecommendations(Long userId) {
        try {
            String url = mlServiceUrl + "/api/recommendations";
            Map<String, Object> request = new HashMap<>();
            request.put("user_id", userId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            
            @SuppressWarnings("unchecked")
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            return response.getBody();
        } catch (Exception e) {
            System.out.println("ML Recommendations error: " + e.getMessage());
            return null;
        }
    }
}