package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.ManageSponsorshipLevelUseCase;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ManageSponsorshipLevelUseCaseImpl implements ManageSponsorshipLevelUseCase {
    
    // In a real implementation, this would be stored in a database
    // For now, we'll use an in-memory store with default levels
    private final ConcurrentHashMap<String, Boolean> sponsorshipLevels = new ConcurrentHashMap<>();
    
    public ManageSponsorshipLevelUseCaseImpl() {
        // Initialize with default sponsorship levels
        sponsorshipLevels.put("Gold", true);
        sponsorshipLevels.put("Silver", true);
        sponsorshipLevels.put("Bronze", true);
        sponsorshipLevels.put("Platinum", true);
        sponsorshipLevels.put("Diamond", true);
        sponsorshipLevels.put("Community", true);
        sponsorshipLevels.put("Media Partner", true);
        sponsorshipLevels.put("Venue Partner", true);
    }
    
    @Override
    public List<String> getAvailableLevels() {
        return new ArrayList<>(sponsorshipLevels.keySet())
            .stream()
            .sorted()
            .toList();
    }
    
    @Override
    public Result addLevel(String level) {
        if (level == null || level.isBlank()) {
            return Result.createFailure("Sponsorship level cannot be empty");
        }
        
        String normalizedLevel = level.trim();
        
        if (sponsorshipLevels.containsKey(normalizedLevel)) {
            return Result.createFailure("Sponsorship level already exists");
        }
        
        sponsorshipLevels.put(normalizedLevel, true);
        return Result.createSuccess();
    }
    
    @Override
    public Result removeLevel(String level) {
        if (level == null || level.isBlank()) {
            return Result.createFailure("Sponsorship level cannot be empty");
        }
        
        String normalizedLevel = level.trim();
        
        // Check if it's a default level that shouldn't be removed
        List<String> defaultLevels = List.of("Gold", "Silver", "Bronze");
        if (defaultLevels.contains(normalizedLevel)) {
            return Result.createFailure("Cannot remove default sponsorship level");
        }
        
        if (!sponsorshipLevels.containsKey(normalizedLevel)) {
            return Result.createFailure("Sponsorship level not found");
        }
        
        // TODO: In a real implementation, check if any sponsorships are using this level
        // For now, we'll just remove it
        sponsorshipLevels.remove(normalizedLevel);
        return Result.createSuccess();
    }
    
    @Override
    public boolean levelExists(String level) {
        if (level == null || level.isBlank()) {
            return false;
        }
        return sponsorshipLevels.containsKey(level.trim());
    }
}