package com.dominikdorn.javavienna.portal.port.out;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpeakerDetailQueryPort {
    
    /**
     * Speaker detail data with all information needed for the detail view.
     */
    record SpeakerDetail(
        Long id,
        String name,
        String bio,
        String profilePicUrl,
        UUID profileImageUuid,
        String currentCompanyName,
        String currentJobTitle,
        String linkedinUrl,
        String twitterHandle,
        String githubHandle,
        String websiteUrl,
        List<TalkDetail> talks,
        List<CareerDetail> careerHistory
    ) {}
    
    /**
     * Talk details with event and company information at the time of the talk.
     */
    record TalkDetail(
        Long talkId,
        String title,
        Integer durationMinutes,
        Long eventId,
        String eventTitle,
        OffsetDateTime eventStartDateTime,
        String companyNameAtEvent,
        String jobTitleAtEvent
    ) {}
    
    /**
     * Career history details.
     */
    record CareerDetail(
        Long companyId,
        String companyName,
        String jobTitle,
        LocalDate startDate,
        LocalDate endDate,
        boolean isCurrent
    ) {}
    
    /**
     * Find speaker details by ID with all related data in optimized queries.
     */
    Optional<SpeakerDetail> findSpeakerDetailById(Long speakerId);
}