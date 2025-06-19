package com.dominikdorn.javavienna.portal.domain.service;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Domain service for generating event descriptions.
 * Contains business logic for formatting event agendas and descriptions.
 */
public class EventDescriptionGenerator {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final int DOORS_OPEN_TO_START_MINUTES = 20;
    private static final int ORGANIZATIONAL_STUFF_MINUTES = 10;
    private static final int PIZZA_BREAK_MINUTES = 25;
    private static final int RAFFLE_MINUTES = 5;
    private static final int NETWORKING_DELAY_MINUTES = 10;
    
    /**
     * Generates a complete event description including agenda and talk details.
     * 
     * @param event The event draft record
     * @param talks List of talks for the event
     * @param speakers Map of speaker IDs to speaker records
     * @return The generated description
     */
    public String generateDescription(EventDraftRecord event, List<TalkRecord> talks, Map<Long, SpeakerRecord> speakers) {
        StringBuilder description = new StringBuilder();
        
        // Add basic event description if provided
        if (event.description() != null && !event.description().trim().isEmpty()) {
            description.append(event.description()).append("\n\n");
        }
        
        // Generate agenda
        appendAgenda(description, event, talks, speakers);
        
        // Add talk details
        if (!talks.isEmpty()) {
            appendTalkDetails(description, talks, speakers);
        }
        
        return description.toString().trim();
    }
    
    private void appendAgenda(StringBuilder description, EventDraftRecord event, List<TalkRecord> talks, Map<Long, SpeakerRecord> speakers) {
        description.append("Agenda:\n");
        description.append(formatTime(event.startDateTime().toLocalTime().format(TIME_FORMATTER)))
                   .append(" doors open\n");
        
        if (talks.isEmpty()) {
            return;
        }
        
        int cumulativeMinutes = DOORS_OPEN_TO_START_MINUTES;
        
        // Organizational stuff
        description.append(formatTime(addMinutesToTime(event.startDateTime(), cumulativeMinutes)))
                   .append(" organizational stuff\n");
        cumulativeMinutes += ORGANIZATIONAL_STUFF_MINUTES;
        
        // Talks and breaks
        for (int i = 0; i < talks.size(); i++) {
            TalkRecord talk = talks.get(i);
            appendTalkAgendaItem(description, event, talk, speakers, cumulativeMinutes);
            cumulativeMinutes += talk.durationMinutes();
            
            // Add break after first talk if there are multiple talks
            if (i == 0 && talks.size() > 1) {
                appendPizzaBreakAndRaffle(description, event, cumulativeMinutes);
                cumulativeMinutes += PIZZA_BREAK_MINUTES + RAFFLE_MINUTES;
            }
        }
        
        // Networking time
        description.append(formatTime(addMinutesToTime(event.startDateTime(), cumulativeMinutes + NETWORKING_DELAY_MINUTES)))
                   .append(" Networking nearby\n");
    }
    
    private void appendTalkAgendaItem(StringBuilder description, EventDraftRecord event, TalkRecord talk, 
                                      Map<Long, SpeakerRecord> speakers, int startMinutes) {
        String startTime = formatTime(addMinutesToTime(event.startDateTime(), startMinutes));
        String endTime = formatTime(addMinutesToTime(event.startDateTime(), startMinutes + talk.durationMinutes()));
        
        description.append(startTime).append(" - ").append(endTime)
                   .append(" ").append(talk.title());
        
        // Add speaker names
        List<String> speakerNames = talk.speakerIds().stream()
            .map(speakers::get)
            .filter(speaker -> speaker != null)
            .map(SpeakerRecord::name)
            .collect(Collectors.toList());
        
        if (!speakerNames.isEmpty()) {
            description.append(" - ").append(String.join(", ", speakerNames));
        }
        
        description.append("\n");
    }
    
    private void appendPizzaBreakAndRaffle(StringBuilder description, EventDraftRecord event, int startMinutes) {
        String breakStart = formatTime(addMinutesToTime(event.startDateTime(), startMinutes));
        String breakEnd = formatTime(addMinutesToTime(event.startDateTime(), startMinutes + PIZZA_BREAK_MINUTES));
        description.append(breakStart).append(" - ").append(breakEnd)
                   .append(" Pizza break\n");
        
        // Add raffle time
        String raffleStart = formatTime(addMinutesToTime(event.startDateTime(), startMinutes + PIZZA_BREAK_MINUTES));
        String raffleEnd = formatTime(addMinutesToTime(event.startDateTime(), startMinutes + PIZZA_BREAK_MINUTES + RAFFLE_MINUTES));
        description.append(raffleStart).append(" - ").append(raffleEnd)
                   .append(" Raffle\n");
    }
    
    private void appendTalkDetails(StringBuilder description, List<TalkRecord> talks, Map<Long, SpeakerRecord> speakers) {
        description.append("\n");
        
        for (TalkRecord talk : talks) {
            appendTalkDetail(description, talk, speakers);
        }
    }
    
    private void appendTalkDetail(StringBuilder description, TalkRecord talk, Map<Long, SpeakerRecord> speakers) {
        description.append(talk.title()).append("\n");
        
        if (talk.description() != null && !talk.description().trim().isEmpty()) {
            description.append(talk.description()).append("\n");
        }
        
        // Add speaker bios
        List<SpeakerRecord> talkSpeakers = talk.speakerIds().stream()
            .map(speakers::get)
            .filter(speaker -> speaker != null)
            .collect(Collectors.toList());
        
        if (!talkSpeakers.isEmpty()) {
            appendSpeakerBios(description, talkSpeakers);
        }
    }
    
    private void appendSpeakerBios(StringBuilder description, List<SpeakerRecord> speakers) {
        description.append("\n");
        description.append(speakers.size() == 1 ? "About the Speaker\n" : "About the Speakers\n");
        
        for (SpeakerRecord speaker : speakers) {
            appendSpeakerBio(description, speaker);
        }
    }
    
    private void appendSpeakerBio(StringBuilder description, SpeakerRecord speaker) {
        description.append(speaker.name());
        
        if (speaker.title() != null && speaker.company() != null) {
            description.append(" is ").append(speaker.title())
                       .append(" at ").append(speaker.company());
        } else if (speaker.company() != null) {
            description.append(" works at ").append(speaker.company());
        }
        description.append(". ");
        
        if (speaker.bio() != null && !speaker.bio().trim().isEmpty()) {
            description.append(speaker.bio());
        }
        description.append("\n\n");
    }
    
    private String formatTime(String time) {
        return time;
    }
    
    private String addMinutesToTime(java.time.OffsetDateTime baseTime, int minutes) {
        return baseTime.plusMinutes(minutes).toLocalTime().format(TIME_FORMATTER);
    }
}