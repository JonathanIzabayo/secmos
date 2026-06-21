package com.secmos.util;

// Remove @Component annotation
public class InitialsGenerator {
    
    /**
     * Generate initials from full name
     * Examples:
     * "Izabayo Jonathan" → "IJ"
     * "John Michael Doe" → "JMD"
     * "Alice Smith" → "AS"
     * "John" → "J"
     */
    public static String generateInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "U"; // Default for Unknown
        }
        
        String[] words = fullName.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        
        for (String word : words) {
            if (!word.isEmpty()) {
                initials.append(Character.toUpperCase(word.charAt(0)));
            }
        }
        
        return initials.toString();
    }
}