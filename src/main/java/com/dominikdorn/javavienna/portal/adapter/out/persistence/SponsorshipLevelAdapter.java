package com.dominikdorn.javavienna.portal.adapter.out.persistence;

import com.dominikdorn.javavienna.portal.port.out.SponsorshipLevelPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adapter for managing sponsorship levels.
 * Currently uses in-memory storage but can be easily replaced with database persistence.
 */
@Component
public class SponsorshipLevelAdapter implements SponsorshipLevelPort {
    
    // In-memory storage for sponsorship levels
    // In production, this would be stored in a database table
    private final Set<String> sponsorshipLevels = ConcurrentHashMap.newKeySet();
    
    // Default levels that cannot be removed
    private static final Set<String> DEFAULT_LEVELS = Set.of("Gold", "Silver", "Bronze");
    
    public SponsorshipLevelAdapter() {
        initializeDefaultLevels();
    }
    
    private void initializeDefaultLevels() {
        sponsorshipLevels.add("Gold");
        sponsorshipLevels.add("Silver");
        sponsorshipLevels.add("Bronze");
        sponsorshipLevels.add("Platinum");
        sponsorshipLevels.add("Diamond");
        sponsorshipLevels.add("Community");
        sponsorshipLevels.add("Media Partner");
        sponsorshipLevels.add("Venue Partner");
    }
    
    @Override
    public List<String> findAll() {
        return List.copyOf(sponsorshipLevels);
    }
    
    @Override
    public boolean add(String level) {
        return sponsorshipLevels.add(level);
    }
    
    @Override
    public boolean remove(String level) {
        return sponsorshipLevels.remove(level);
    }
    
    @Override
    public boolean exists(String level) {
        return sponsorshipLevels.contains(level);
    }
    
    @Override
    public boolean isDefaultLevel(String level) {
        return DEFAULT_LEVELS.contains(level);
    }
    
    @Override
    public boolean isInUse(String level) {
        // TODO: When sponsorship functionality is implemented, check if any sponsorships use this level
        // For now, return false to allow removal of non-default levels
        return false;
    }
}