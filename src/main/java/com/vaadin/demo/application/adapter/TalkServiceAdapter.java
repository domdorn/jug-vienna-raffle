package com.vaadin.demo.application.adapter;

import com.vaadin.demo.application.adapter.out.persistence.data.Talk;
import com.vaadin.demo.application.adapter.out.persistence.repository.EventDraftRepository;
import com.vaadin.demo.application.adapter.out.persistence.repository.SpeakerRepository;
import com.vaadin.demo.application.adapter.out.persistence.repository.TalkRepository;
import com.vaadin.demo.application.application.port.out.TalkPort;
import com.vaadin.demo.application.domain.model.TalkRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TalkServiceAdapter implements TalkPort {
    
    private final TalkRepository talkRepository;
    private final EventDraftRepository eventDraftRepository;
    private final SpeakerRepository speakerRepository;
    
    @Override
    public TalkRecord save(TalkRecord talk, Long eventDraftId) {
        log.debug("Saving talk: {} for event draft: {}", talk.title(), eventDraftId);
        
        var eventDraft = eventDraftRepository.findById(eventDraftId)
            .orElseThrow(() -> new IllegalArgumentException("Event draft not found with id: " + eventDraftId));
        
        Talk entity;
        if (talk.id() != null) {
            entity = talkRepository.findById(talk.id())
                .map(existing -> Mapper.updateTalkEntity(existing, talk))
                .orElse(Mapper.toTalkEntity(talk));
        } else {
            entity = Mapper.toTalkEntity(talk);
            
            // Set order index for new talks
            if (entity.getOrderIndex() == null || entity.getOrderIndex() == 0) {
                Integer maxOrder = talkRepository.findMaxOrderIndexByEventDraftId(eventDraftId);
                entity.setOrderIndex(maxOrder != null ? maxOrder + 1 : 1);
            }
        }
        
        entity.setEventDraft(eventDraft);
        
        // Update speakers
        entity.getSpeakers().clear();
        if (talk.speakerIds() != null && !talk.speakerIds().isEmpty()) {
            var speakers = speakerRepository.findAllById(talk.speakerIds());
            entity.getSpeakers().addAll(speakers);
        }
        
        var saved = talkRepository.save(entity);
        log.info("Saved talk with id: {} for event draft: {}", saved.getId(), eventDraftId);
        
        return Mapper.toTalkRecord(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TalkRecord> findById(Long id) {
        log.debug("Finding talk by id: {}", id);
        return talkRepository.findById(id)
            .map(Mapper::toTalkRecord);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TalkRecord> findByEventDraftId(Long eventDraftId) {
        log.debug("Finding talks for event draft: {}", eventDraftId);
        return talkRepository.findByEventDraftIdWithSpeakers(eventDraftId).stream()
            .map(Mapper::toTalkRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TalkRecord> findBySpeakerId(Long speakerId) {
        log.debug("Finding talks for speaker: {}", speakerId);
        return talkRepository.findBySpeakerId(speakerId).stream()
            .map(Mapper::toTalkRecord)
            .toList();
    }
    
    @Override
    public void deleteById(Long id) {
        log.info("Deleting talk with id: {}", id);
        talkRepository.deleteById(id);
    }
    
    @Override
    public void reorderTalks(Long eventDraftId, List<Long> talkIds) {
        log.info("Reordering talks for event draft: {}", eventDraftId);
        
        var talks = talkRepository.findByEventDraftIdOrderByOrderIndex(eventDraftId);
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
        return Mapper.toTalkRecord(saved);
    }
}