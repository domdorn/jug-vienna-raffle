package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;

import java.util.List;
import java.util.Optional;

public interface TalkPort {
    
    TalkRecord save(TalkRecord talk, Long eventId);
    
    Optional<TalkRecord> findById(Long id);
    
    List<TalkRecord> findByEventId(Long eventId);
    
    List<TalkRecord> findBySpeakerId(Long speakerId);
    
    List<TalkRecord> findBySpeakerIdsContaining(Long speakerId);
    
    boolean deleteById(Long id);
    
    void reorderTalks(Long eventId, List<Long> talkIds);
    
    TalkRecord updateSpeakers(Long talkId, List<Long> speakerIds);
    
    Long findEventIdForTalk(Long talkId);
}