package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.in.TalkApplicationService;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TalkApplicationServiceImpl implements TalkApplicationService {
    
    private final TalkPort talkPort;
    
    @Override
    @Transactional(readOnly = true)
    public List<TalkRecord> getAllTalks() {
        log.debug("Getting all talks");
        // There's no findAll in TalkPort, would need to implement this differently
        throw new UnsupportedOperationException("Getting all talks is not supported");
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TalkRecord> getTalksByEventId(Long eventId) {
        log.debug("Getting talks for event: {}", eventId);
        return talkPort.findByEventId(eventId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TalkRecord> getTalkById(Long id) {
        log.debug("Getting talk by id: {}", id);
        return talkPort.findById(id);
    }
    
    @Override
    @Transactional
    public TalkRecord saveTalk(TalkRecord talk, Long eventId) {
        log.debug("Saving talk for event {}: {}", eventId, talk.title());
        return talkPort.save(talk, eventId);
    }
    
    @Override
    @Transactional
    public TalkRecord updateTalk(TalkRecord talk) {
        log.debug("Updating talk: {}", talk.title());
        if (talk.id() == null) {
            throw new IllegalArgumentException("Cannot update talk without ID");
        }
        
        // Find the existing talk to get the event ID
        Optional<TalkRecord> existingTalk = talkPort.findById(talk.id());
        if (existingTalk.isEmpty()) {
            throw new IllegalArgumentException("Talk not found with ID: " + talk.id());
        }
        
        // Get the event ID from the existing talk's event relationship
        // We need to find which event this talk belongs to
        // Since we don't have a direct way to get event ID from talk, we'll need to search
        // This is a limitation of the current design, but we can work around it
        
        // For now, we'll use a workaround: save method in TalkPersistenceAdapter
        // already handles updates when talk has an ID, so we need to find the event ID
        Long eventId = findEventIdForTalk(talk.id());
        
        return talkPort.save(talk, eventId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long getEventIdForTalk(Long talkId) {
        return talkPort.findEventIdForTalk(talkId);
    }
    
    private Long findEventIdForTalk(Long talkId) {
        return getEventIdForTalk(talkId);
    }
    
    @Override
    @Transactional
    public void deleteTalk(Long id) {
        log.debug("Deleting talk with id: {}", id);
        talkPort.deleteById(id);
    }
    
    @Override
    @Transactional
    public List<TalkRecord> saveTalksForEvent(Long eventId, List<TalkRecord> talks) {
        log.debug("Saving {} talks for event {}", talks.size(), eventId);
        
        return talks.stream()
            .map(talk -> talkPort.save(talk, eventId))
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void deleteRemovedTalks(Long eventId, List<Long> currentTalkIds) {
        log.debug("Deleting removed talks for event {}", eventId);
        
        // Get all existing talks for the event
        List<TalkRecord> existingTalks = talkPort.findByEventId(eventId);
        
        // Find talks that should be deleted (exist in DB but not in current list)
        List<Long> talksToDelete = existingTalks.stream()
            .map(TalkRecord::id)
            .filter(id -> !currentTalkIds.contains(id))
            .collect(Collectors.toList());
        
        // Delete the removed talks
        for (Long talkId : talksToDelete) {
            log.debug("Deleting talk: {}", talkId);
            talkPort.deleteById(talkId);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TalkRecord> getTalksBySpeakerId(Long speakerId) {
        log.debug("Getting talks for speaker: {}", speakerId);
        return talkPort.findBySpeakerId(speakerId);
    }
}