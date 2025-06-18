package com.dominikdorn.javavienna.portal.adapter.in.views.util;

/**
 * Utility class for obfuscating sensitive data to protect privacy during screen sharing
 */
public class PrivacyUtil {
    
    /**
     * Obfuscate a full name by showing only the first name and first initial of the last name
     * Examples:
     * - "Dominik Dorn" → "Dominik D."
     * - "John Smith Johnson" → "John S."
     * - "Maria" → "Maria"
     * - null or empty → original value
     * 
     * @param fullName the full name to obfuscate
     * @return obfuscated name
     */
    public static String obfuscateName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return fullName;
        }
        
        String trimmed = fullName.trim();
        String[] parts = trimmed.split("\\s+");
        
        if (parts.length == 1) {
            // Only first name, return as is
            return parts[0];
        }
        
        // Return first name + first initial of last name
        return parts[0] + " " + parts[parts.length - 1].charAt(0) + ".";
    }
    
    /**
     * Obfuscate an email address by showing only the username part and first few characters of the domain
     * Examples:
     * - "dominik@dominikdorn.com" → "dominik@dom..."
     * - "user@example.org" → "user@exa..."
     * - "test@a.co" → "test@a..."
     * - null or empty → original value
     * - invalid email → original value
     * 
     * @param email the email address to obfuscate
     * @return obfuscated email
     */
    public static String obfuscateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return email;
        }
        
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        
        if (atIndex == -1 || atIndex == 0 || atIndex == trimmed.length() - 1) {
            // Invalid email format, return as is
            return email;
        }
        
        String username = trimmed.substring(0, atIndex);
        String domain = trimmed.substring(atIndex + 1);
        
        // Show first 3 characters of domain (or full domain if shorter than 3)
        String domainPrefix = domain.length() <= 3 ? domain : domain.substring(0, 3);
        
        return username + "@" + domainPrefix + "...";
    }
    
    /**
     * Obfuscate a meetup ID by showing only the first few characters
     * Examples:
     * - "123456789" → "123..."
     * - "abc" → "abc"
     * - null or empty → original value
     * 
     * @param meetupId the meetup ID to obfuscate
     * @return obfuscated meetup ID
     */
    public static String obfuscateMeetupId(String meetupId) {
        if (meetupId == null || meetupId.trim().isEmpty()) {
            return meetupId;
        }
        
        String trimmed = meetupId.trim();
        
        if (trimmed.length() <= 3) {
            return trimmed;
        }
        
        return trimmed.substring(0, 3) + "...";
    }
    
    /**
     * Apply privacy obfuscation to a name if privacy mode is enabled
     * 
     * @param name the name to potentially obfuscate
     * @param privacyMode whether privacy mode is enabled
     * @return original name or obfuscated name based on privacy mode
     */
    public static String applyNamePrivacy(String name, boolean privacyMode) {
        return privacyMode ? obfuscateName(name) : name;
    }
    
    /**
     * Apply privacy obfuscation to an email if privacy mode is enabled
     * 
     * @param email the email to potentially obfuscate
     * @param privacyMode whether privacy mode is enabled
     * @return original email or obfuscated email based on privacy mode
     */
    public static String applyEmailPrivacy(String email, boolean privacyMode) {
        return privacyMode ? obfuscateEmail(email) : email;
    }
    
    /**
     * Apply privacy obfuscation to a meetup ID if privacy mode is enabled
     * 
     * @param meetupId the meetup ID to potentially obfuscate
     * @param privacyMode whether privacy mode is enabled
     * @return original meetup ID or obfuscated meetup ID based on privacy mode
     */
    public static String applyMeetupIdPrivacy(String meetupId, boolean privacyMode) {
        return privacyMode ? obfuscateMeetupId(meetupId) : meetupId;
    }
}