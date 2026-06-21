package com.secmos.scheduler;

import com.secmos.entity.User;
import com.secmos.service.IntelligenceService;
import com.secmos.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IntelligenceScheduler {

    private static final Logger logger = LoggerFactory.getLogger(IntelligenceScheduler.class);

    @Autowired
    private IntelligenceService intelligenceService;

    @Autowired
    private UserService userService;

    // Runs every day at 00:05 AM (5 minutes past midnight)
    @Scheduled(cron = "0 5 0 * * *")
    public void runDailyIntelligence() {
        logger.info("Starting daily intelligence engine...");
        
        List<User> activeUsers = userService.getAllActiveUsers();
        int processedCount = 0;
        
        for (User user : activeUsers) {
            try {
                intelligenceService.runFullIntelligenceForUser(user);
                processedCount++;
                logger.info("Processed intelligence for user: {}", user.getEmail());
            } catch (Exception e) {
                logger.error("Error processing intelligence for user {}: {}", user.getEmail(), e.getMessage());
            }
        }
        
        logger.info("Daily intelligence completed. Processed {} users", processedCount);
    }

    // Runs every hour to check anomalies (for real-time alerts)
    @Scheduled(cron = "0 0 * * * *")
    public void hourlyAnomalyCheck() {
        logger.debug("Running hourly anomaly check...");
        
        List<User> activeUsers = userService.getAllActiveUsers();
        
        for (User user : activeUsers) {
            try {
                intelligenceService.checkAnomalyAndGenerateAlerts(user);
            } catch (Exception e) {
                logger.error("Error in anomaly check for user {}: {}", user.getEmail(), e.getMessage());
            }
        }
    }
}