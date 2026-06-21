package com.secmos.util;

import org.springframework.stereotype.Component;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class ReferenceNumberGenerator {
    
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    
    /**
     * Generate unique reference number
     * Format: REF-YYYYMM-XXXXXX (where XXXXXX is random alphanumeric)
     * Example: REF-202606-8F4K92
     */
    public static String generateReferenceNumber() {
        String datePrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String randomSuffix = generateRandomString(6);
        return String.format("REF-%s-%s", datePrefix, randomSuffix);
    }
    
    /**
     * Generate random alphanumeric string
     */
    private static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }
    
    /**
     * Generate reference number for specific month
     */
    public static String generateReferenceNumberForMonth(int year, int month) {
        String monthPrefix = String.format("%d%02d", year, month);
        String randomSuffix = generateRandomString(6);
        return String.format("REF-%s-%s", monthPrefix, randomSuffix);
    }
}