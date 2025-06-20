package com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Talk;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.EventRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.TalkRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TalkPersistenceAdapter implements TalkPort {
    
    private final TalkRepository talkRepository;
    private final EventRepository eventRepository;
    private final SpeakerRepository speakerRepository;
    
    @Override
    public TalkRecord save(TalkRecord talk, Long eventId) {
        log.debug("Saving talk: {} for event: {}", talk.title(), eventId);
        
        var event = eventRepository.findById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found with id: " + eventId));
        
        Talk entity;
        if (talk.id() != null) {
            entity = talkRepository.findById(talk.id())
                .map(existing -> EntityToDomainMapper.updateTalkEntity(existing, talk))
                .orElse(EntityToDomainMapper.toTalkEntity(talk));
        } else {
            entity = EntityToDomainMapper.toTalkEntity(talk);
            
            // Set order index for new talks
            if (entity.getOrderIndex() == null || entity.getOrderIndex() == 0) {
                Integer maxOrder = talkRepository.findMaxOrderIndexByEventId(eventId);
                entity.setOrderIndex(maxOrder != null ? maxOrder + 1 : 1);
            }
        }
        
        entity.setEvent(event);
        
        // Update speakers
        entity.getSpeakers().clear();
        if (talk.speakerIds() != null && !talk.speakerIds().isEmpty()) {
            var speakers = speakerRepository.findAllById(talk.speakerIds());
            entity.getSpeakers().addAll(speakers);
        }
        
        var saved = talkRepository.save(entity);
        log.info("Saved talk with id: {} for event: {}", saved.getId(), eventId);
        
        return EntityToDomainMapper.toTalkRecord(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TalkRecord> findById(Long id) {
        log.debug("Finding talk by id: {}", id);
        return talkRepository.findById(id)
            .map(EntityToDomainMapper::toTalkRecord);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TalkRecord> findByEventId(Long eventId) {
        log.debug("Finding talks for event: {}", eventId);
        return talkRepository.findByEventIdWithSpeakers(eventId).stream()
            .map(EntityToDomainMapper::toTalkRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TalkRecord> findBySpeakerId(Long speakerId) {
        log.debug("Finding talks for speaker: {}", speakerId);
        return talkRepository.findBySpeakerId(speakerId).stream()
            .map(EntityToDomainMapper::toTalkRecord)
            .toList();
    }
    
    @Override
    public void deleteById(Long id) {
        log.info("Deleting talk with id: {}", id);
        talkRepository.deleteById(id);
    }
    
    @Override
    public void reorderTalks(Long eventId, List<Long> talkIds) {
        log.info("Reordering talks for event: {}", eventId);
        
        var talks = talkRepository.findByEventIdOrderByOrderIndex(eventId);
        for (int i = 0; i < talkIds.size(); i++) {
            final int order = i + 1;
            final Long talkId = talkIds.get(i);
            talks.stream()
                .filter(talk -> talk.getId().equals(talkId))
                .findFirst()
                .ifPresent(talk -> {
                    talk.setOrderIndex(order);
                    talkRepository.save(talk);
                });
        }
    }
    
    @Override
    public TalkRecord updateSpeakers(Long talkId, List<Long> speakerIds) {
        log.info("Updating speakers for talk: {}", talkId);
        
        var talk = talkRepository.findById(talkId)
            .orElseThrow(() -> new IllegalArgumentException("Talk not found with id: " + talkId));
        
        talk.getSpeakers().clear();
        if (speakerIds != null && !speakerIds.isEmpty()) {
            var speakers = speakerRepository.findAllById(speakerIds);
            talk.getSpeakers().addAll(speakers);
        }
        
        var saved = talkRepository.save(talk);
        return EntityToDomainMapper.toTalkRecord(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long findEventIdForTalk(Long talkId) {
        log.debug("Finding event ID for talk: {}", talkId);
        Long eventId = talkRepository.findEventIdByTalkId(talkId);
        if (eventId == null) {
            throw new IllegalArgumentException("Talk not found or not associated with an event: " + talkId);
        }
        return eventId;
    }
}