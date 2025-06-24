package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.ReorderTalksUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class ReorderTalksUseCaseImpl implements ReorderTalksUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(ReorderTalksUseCaseImpl.class);
    
    private final TalkWritePort talkWritePort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.eventId() == null) {
                return Result.createFailure("Event ID is required");
            }
            
            if (input.talkIds() == null || input.talkIds().isEmpty()) {
                return Result.createFailure("Talk IDs list is required");
            }
            
            // Get all talks for the event
            List<TalkRecord> existingTalks = talkWritePort.findByEventId(input.eventId());
            
            // Validate that all provided talk IDs belong to the event
            Map<Long, TalkRecord> talksById = new HashMap<>();
            for (TalkRecord talk : existingTalks) {
                talksById.put(talk.id(), talk);
            }
            
            for (Long talkId : input.talkIds()) {
                if (!talksById.containsKey(talkId)) {
                    return Result.createFailure("Talk with ID " + talkId + " does not belong to this event");
                }
            }
            
            // Check if all talks are included
            if (input.talkIds().size() != existingTalks.size()) {
                return Result.createFailure("All talks must be included in the reordering");
            }
            
            // Use the reorderTalks method from TalkWritePort
            talkWritePort.reorderTalks(input.eventId(), input.talkIds());
            
            logger.info("Reordered {} talks for event {}", input.talkIds().size(), input.eventId());
            
            return Result.createSuccess();
            
        } catch (Exception e) {
            logger.error("Error reordering talks for event {}", input.eventId(), e);
            return Result.createFailure("Failed to reorder talks: " + e.getMessage());
        }
    }
}