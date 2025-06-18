package com.vaadin.demo.application.adapter.out.meetup;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vaadin.demo.application.adapter.out.meetupclient.MeetupAPIClient;
import com.vaadin.demo.application.application.port.out.MeetupApiPort;
import com.vaadin.demo.application.domain.model.EventDraftRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter for interacting with the Meetup GraphQL API
 */
@Component
public class MeetupApiAdapter implements MeetupApiPort {
    
    private static final Logger logger = LoggerFactory.getLogger(MeetupApiAdapter.class);
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
    
    private final MeetupAPIClient meetupAPIClient;
    private final String groupUrlname;
    private final ObjectMapper objectMapper;
    
    public MeetupApiAdapter(MeetupAPIClient meetupAPIClient,
                           @Value("${meetup.group.urlname:java-vienna}") String groupUrlname) {
        this.meetupAPIClient = meetupAPIClient;
        this.groupUrlname = groupUrlname;
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    public String createEvent(EventDraftRecord event, String description) throws MeetupApiException {
        // Build the mutation with inline parameters
        StringBuilder mutation = new StringBuilder();
        mutation.append("mutation { createEvent(input: {");
        mutation.append("groupUrlname: \"").append(groupUrlname).append("\", ");
        mutation.append("title: \"").append(escapeGraphQLString(event.title())).append("\", ");
        mutation.append("description: \"").append(escapeGraphQLString(description)).append("\", ");
        mutation.append("startDateTime: \"").append(event.startDateTime().format(ISO_FORMATTER)).append("\"");
        
        if (event.duration() != null) {
            mutation.append(", duration: \"").append(event.duration()).append("\"");
        }
        
        // For online events, we'll use the howToFindUs field to specify the online meeting link
        // For physical events, we'd need to specify a venueId from available venues
        if ("online".equals(event.venueId())) {
            mutation.append(", isOnline: true");
            if (event.howToFindUs() != null) {
                mutation.append(", howToFindUs: \"").append(escapeGraphQLString(event.howToFindUs())).append("\"");
            }
        } else {
            // For physical events, we'd need a valid venueId
            // For now, we'll leave this unspecified which might default to TBD
        }
        
        if (event.question() != null) {
            mutation.append(", question: \"").append(escapeGraphQLString(event.question())).append("\"");
        }
        
        if (event.guestLimit() != null) {
            mutation.append(", guestLimit: ").append(event.guestLimit());
        }
        
        mutation.append(", publishStatus: PUBLISHED");
        mutation.append("}) { event { id eventUrl } errors { code message field } } }");
        
        try {
            String response = meetupAPIClient.queryNew(mutation.toString());
            
            Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);
            Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
            
            if (data == null) {
                throw new MeetupApiException("No data in response: " + response);
            }
            
            Map<String, Object> createEvent = (Map<String, Object>) data.get("createEvent");
            
            // Check if there are actual errors (not just an empty array)
            if (createEvent.containsKey("errors") && createEvent.get("errors") != null) {
                List<Object> errors = (List<Object>) createEvent.get("errors");
                if (!errors.isEmpty()) {
                    throw new MeetupApiException("Meetup API returned errors: " + errors);
                }
            }
            
            Map<String, Object> eventData = (Map<String, Object>) createEvent.get("event");
            return (String) eventData.get("id");
            
        } catch (Exception e) {
            logger.error("Failed to create event on Meetup", e);
            throw new MeetupApiException("Failed to create event on Meetup", e);
        }
    }
    
    @Override
    public void updateEvent(String meetupEventId, EventDraftRecord event, String description) throws MeetupApiException {
        // Build the mutation with inline parameters
        StringBuilder mutation = new StringBuilder();
        mutation.append("mutation { updateEvent(input: {");
        mutation.append("eventId: \"").append(meetupEventId).append("\", ");
        mutation.append("title: \"").append(escapeGraphQLString(event.title())).append("\", ");
        mutation.append("description: \"").append(escapeGraphQLString(description)).append("\", ");
        mutation.append("startDateTime: \"").append(event.startDateTime().format(ISO_FORMATTER)).append("\"");
        
        if (event.duration() != null) {
            mutation.append(", duration: \"").append(event.duration()).append("\"");
        }
        
        if ("online".equals(event.venueId())) {
            mutation.append(", isOnline: true");
            if (event.howToFindUs() != null) {
                mutation.append(", howToFindUs: \"").append(escapeGraphQLString(event.howToFindUs())).append("\"");
            }
        }
        
        if (event.question() != null) {
            mutation.append(", question: \"").append(escapeGraphQLString(event.question())).append("\"");
        }
        
        if (event.guestLimit() != null) {
            mutation.append(", guestLimit: ").append(event.guestLimit());
        }
        
        mutation.append("}) { event { id eventUrl } errors { code message field } } }");
        
        try {
            String response = meetupAPIClient.queryNew(mutation.toString());
            
            Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);
            Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
            
            if (data == null) {
                throw new MeetupApiException("No data in response: " + response);
            }
            
            Map<String, Object> updateEvent = (Map<String, Object>) data.get("updateEvent");
            
            // Check if there are actual errors (not just an empty array)
            if (updateEvent.containsKey("errors") && updateEvent.get("errors") != null) {
                List<Object> errors = (List<Object>) updateEvent.get("errors");
                if (!errors.isEmpty()) {
                    throw new MeetupApiException("Meetup API returned errors: " + errors);
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to update event on Meetup", e);
            throw new MeetupApiException("Failed to update event on Meetup", e);
        }
    }
    
    @Override
    public String getEventUrl(String meetupEventId) {
        // Construct the event URL based on the group urlname and event ID
        return String.format("https://www.meetup.com/%s/events/%s", groupUrlname, meetupEventId);
    }
    
    private String escapeGraphQLString(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
}