package com.dominikdorn.javavienna.portal.port.out;

import java.util.List;
import java.util.UUID;

public interface SpeakerListQueryPort {
    
    /**
     * Data exactly as needed by the speakers list view
     */
    record SpeakerListItem(
        Long id,
        String name,
        String bio,
        UUID profileImageUuid,
        String profilePicUrl,
        String currentCompanyName,
        String jobTitle,
        int talkCount,
        int upcomingTalkCount,
        boolean hasGithub,
        boolean hasLinkedIn,
        boolean hasTwitter
    ) {}
    
    /**
     * Get all active speakers with their current company and talk statistics
     * in a single efficient query
     */
    List<SpeakerListItem> findAllActiveSpeakersForListView();
    
    /**
     * Search speakers by name or company with all display data
     */
    List<SpeakerListItem> searchSpeakersForListView(String searchTerm);
}