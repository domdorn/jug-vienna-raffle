package com.vaadin.demo.application.application.port.out;

import com.vaadin.demo.application.domain.model.TalkRecord;

import java.util.List;
import java.util.Optional;

public interface TalkPort {
    
    TalkRecord save(TalkRecord talk, Long eventDraftId);
    
    Optional<TalkRecord> findById(Long id);
    
    List<TalkRecord> findByEventDraftId(Long eventDraftId);
    
    List<TalkRecord> findBySpeakerId(Long speakerId);
    
    void deleteById(Long id);
    
    void reorderTalks(Long eventDraftId, List<Long> talkIds);
    
    TalkRecord updateSpeakers(Long talkId, List<Long> speakerIds);
}