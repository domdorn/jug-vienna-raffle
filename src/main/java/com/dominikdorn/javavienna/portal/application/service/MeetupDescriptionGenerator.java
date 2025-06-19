package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.port.in.DescriptionGeneratorService;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MeetupDescriptionGenerator implements DescriptionGeneratorService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    @Override
    public String generateDescription(EventDraftRecord event, List<TalkRecord> talks, Map<Long, SpeakerRecord> speakers) {
        StringBuilder description = new StringBuilder();
        
        // Add basic event description if provided
        if (event.description() != null && !event.description().trim().isEmpty()) {
            description.append(event.description()).append("\n\n");
        }
        
        // Generate agenda
        description.append("Agenda:\n");
        description.append(formatTime(event.startDateTime().toLocalTime().format(TIME_FORMATTER)))
                   .append(" doors open\n");
        
        // Calculate talk times
        int cumulativeMinutes = 20; // 20 minutes after doors open for organizational stuff
        
        if (!talks.isEmpty()) {
            description.append(formatTime(addMinutesToTime(event.startDateTime(), cumulativeMinutes)))
                       .append(" organizational stuff\n");
            cumulativeMinutes += 10; // 10 minutes for organizational stuff
            
            for (int i = 0; i < talks.size(); i++) {
                TalkRecord talk = talks.get(i);
                String startTime = formatTime(addMinutesToTime(event.startDateTime(), cumulativeMinutes));
                String endTime = formatTime(addMinutesToTime(event.startDateTime(), cumulativeMinutes + talk.durationMinutes()));
                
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
                cumulativeMinutes += talk.durationMinutes();
                
                // Add break after first talk if there are multiple talks
                if (i == 0 && talks.size() > 1) {
                    String breakStart = formatTime(addMinutesToTime(event.startDateTime(), cumulativeMinutes));
                    String breakEnd = formatTime(addMinutesToTime(event.startDateTime(), cumulativeMinutes + 25));
                    description.append(breakStart).append(" - ").append(breakEnd)
                               .append(" Pizza break\n");
                    
                    // Add raffle time
                    String raffleTime = formatTime(addMinutesToTime(event.startDateTime(), cumulativeMinutes + 25));
                    description.append(raffleTime).append(" - ")
                               .append(formatTime(addMinutesToTime(event.startDateTime(), cumulativeMinutes + 30)))
                               .append(" Raffle\n");
                    cumulativeMinutes += 30;
                }
            }
            
            // Add networking time at the end
            description.append(formatTime(addMinutesToTime(event.startDateTime(), cumulativeMinutes + 10)))
                       .append(" Networking nearby\n");
        }
        
        // Add talk details
        if (!talks.isEmpty()) {
            description.append("\n");
            
            for (TalkRecord talk : talks) {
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
                    description.append("\n");
                    if (talkSpeakers.size() == 1) {
                        description.append("About the Speaker\n");
                    } else {
                        description.append("About the Speakers\n");
                    }
                    
                    for (SpeakerRecord speaker : talkSpeakers) {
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
                }
            }
        }
        
        return description.toString().trim();
    }
    
    private String formatTime(String time) {
        return time;
    }
    
    private String addMinutesToTime(java.time.OffsetDateTime baseTime, int minutes) {
        return baseTime.plusMinutes(minutes).toLocalTime().format(TIME_FORMATTER);
    }
}