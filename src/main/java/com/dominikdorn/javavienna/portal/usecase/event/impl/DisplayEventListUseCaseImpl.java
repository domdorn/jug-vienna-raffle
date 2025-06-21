package com.dominikdorn.javavienna.portal.usecase.event.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.usecase.event.DisplayEventListUseCase;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventListViewData;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventListViewData.EventListItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisplayEventListUseCaseImpl implements DisplayEventListUseCase {
    
    private final EventDraftPort eventDraftPort;
    private final TalkPort talkPort;
    private final SpeakerPort speakerPort;
    
    @Override
    public EventListViewData execute(Input input) {
        // Fetch events based on filter
        List<EventDraftRecord> events = switch (input.filter()) {
            case ALL -> new ArrayList<>(eventDraftPort.getPublishedEventDrafts());
            case UPCOMING -> new ArrayList<>(eventDraftPort.getUpcomingEvents());
            case PAST -> new ArrayList<>(eventDraftPort.getPastEvents());
        };
        
        // Sort by date (newest first for past, oldest first for upcoming)
        OffsetDateTime now = OffsetDateTime.now();
        events.sort((a, b) -> {
            if (a.startDateTime() == null || b.startDateTime() == null) {
                return 0;
            }
            boolean aIsUpcoming = a.startDateTime().isAfter(now);
            boolean bIsUpcoming = b.startDateTime().isAfter(now);
            
            if (aIsUpcoming && bIsUpcoming) {
                // Both upcoming: oldest first
                return a.startDateTime().compareTo(b.startDateTime());
            } else if (!aIsUpcoming && !bIsUpcoming) {
                // Both past: newest first
                return b.startDateTime().compareTo(a.startDateTime());
            } else {
                // One upcoming, one past: upcoming first
                return aIsUpcoming ? -1 : 1;
            }
        });
        
        // Fetch all talks for all events in one go
        List<Long> eventIds = events.stream()
            .map(EventDraftRecord::id)
            .filter(Objects::nonNull)
            .toList();
        
        Map<Long, List<TalkRecord>> talksByEventId = new HashMap<>();
        for (Long eventId : eventIds) {
            talksByEventId.put(eventId, talkPort.findByEventId(eventId));
        }
        
        // Collect all speaker IDs
        Set<Long> allSpeakerIds = new HashSet<>();
        for (List<TalkRecord> talks : talksByEventId.values()) {
            for (TalkRecord talk : talks) {
                if (talk.speakerIds() != null) {
                    allSpeakerIds.addAll(talk.speakerIds());
                }
            }
        }
        
        // Fetch all speakers in one go
        Map<Long, SpeakerRecord> speakersById = new HashMap<>();
        if (!allSpeakerIds.isEmpty()) {
            List<SpeakerRecord> speakers = speakerPort.findByIds(new ArrayList<>(allSpeakerIds));
            for (SpeakerRecord speaker : speakers) {
                speakersById.put(speaker.id(), speaker);
            }
        }
        
        // Transform to view data
        List<EventListItem> eventItems = events.stream()
            .map(event -> {
                List<TalkRecord> talks = talksByEventId.getOrDefault(event.id(), List.of());
                
                // Get unique speakers for this event
                Set<Long> eventSpeakerIds = new HashSet<>();
                List<String> talkTitles = new ArrayList<>();
                
                for (TalkRecord talk : talks) {
                    talkTitles.add(talk.title());
                    if (talk.speakerIds() != null) {
                        eventSpeakerIds.addAll(talk.speakerIds());
                    }
                }
                
                List<String> speakerNames = eventSpeakerIds.stream()
                    .map(speakersById::get)
                    .filter(Objects::nonNull)
                    .map(SpeakerRecord::name)
                    .sorted()
                    .toList();
                
                boolean isUpcoming = event.startDateTime() != null && 
                    event.startDateTime().isAfter(now);
                
                return new EventListItem(
                    event.id(),
                    event.title(),
                    event.description(),
                    event.startDateTime(),
                    event.duration(),
                    event.venueId(),
                    event.meetupEventUrl(),
                    isUpcoming,
                    talks.size(),
                    eventSpeakerIds.size(),
                    speakerNames,
                    talkTitles,
                    Boolean.TRUE.equals(event.prizesEnabled())
                );
            })
            .toList();
        
        // Count events by type
        int upcomingCount = (int) eventItems.stream()
            .filter(EventListItem::isUpcoming)
            .count();
        int pastCount = eventItems.size() - upcomingCount;
        
        return new EventListViewData(
            eventItems,
            eventItems.size(),
            upcomingCount,
            pastCount
        );
    }
}