package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DeleteTalkUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DeleteTalkUseCaseImpl implements DeleteTalkUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(DeleteTalkUseCaseImpl.class);
    
    private final TalkWritePort talkWritePort;
    
    @Override
    public Result execute(Long talkId) {
        try {
            if (talkId == null) {
                return Result.createFailure("Talk ID is required");
            }
            
            // Check if talk exists
            var talk = talkWritePort.findById(talkId);
            if (talk.isEmpty()) {
                return Result.createFailure("Talk not found with ID: " + talkId);
            }
            
            // Get event ID for the talk
            Long eventId = talkWritePort.findEventIdForTalk(talkId);
            
            // Delete the talk
            talkWritePort.deleteById(talkId);
            
            // Reorder remaining talks for the event
            if (eventId != null) {
                List<TalkRecord> remainingTalks = talkWritePort.findByEventId(eventId);
                List<Long> talkIds = remainingTalks.stream()
                    .sorted((a, b) -> Integer.compare(a.orderIndex(), b.orderIndex()))
                    .map(TalkRecord::id)
                    .toList();
                talkWritePort.reorderTalks(eventId, talkIds);
            }
            
            logger.info("Deleted talk '{}' with ID: {}", talk.get().title(), talkId);
            
            return Result.createSuccess();
            
        } catch (Exception e) {
            logger.error("Error deleting talk with ID: {}", talkId, e);
            return Result.createFailure("Failed to delete talk: " + e.getMessage());
        }
    }
}