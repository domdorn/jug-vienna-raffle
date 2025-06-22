package com.dominikdorn.javavienna.portal.port.out;

import java.util.List;

/**
 * Port for managing sponsorship levels persistence.
 */
public interface SponsorshipLevelPort {
    
    /**
     * Get all sponsorship levels.
     * 
     * @return List of all sponsorship levels
     */
    List<String> findAll();
    
    /**
     * Add a new sponsorship level.
     * 
     * @param level The sponsorship level to add
     * @return true if added successfully, false if already exists
     */
    boolean add(String level);
    
    /**
     * Remove a sponsorship level.
     * 
     * @param level The sponsorship level to remove
     * @return true if removed successfully, false if not found
     */
    boolean remove(String level);
    
    /**
     * Check if a sponsorship level exists.
     * 
     * @param level The sponsorship level to check
     * @return true if exists, false otherwise
     */
    boolean exists(String level);
    
    /**
     * Check if a sponsorship level is a default level that cannot be removed.
     * 
     * @param level The sponsorship level to check
     * @return true if it's a default level, false otherwise
     */
    boolean isDefaultLevel(String level);
    
    /**
     * Check if a sponsorship level is in use by any sponsorship.
     * 
     * @param level The sponsorship level to check
     * @return true if in use, false otherwise
     */
    boolean isInUse(String level);
}