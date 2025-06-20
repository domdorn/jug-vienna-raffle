package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Talk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TalkRepository extends JpaRepository<Talk, Long> {
    
    List<Talk> findByEventIdOrderByOrderIndex(Long eventId);
    
    @Query("SELECT t FROM Talk t LEFT JOIN FETCH t.speakers WHERE t.event.id = :eventId ORDER BY t.orderIndex")
    List<Talk> findByEventIdWithSpeakers(@Param("eventId") Long eventId);
    
    @Query("SELECT t FROM Talk t JOIN t.speakers s WHERE s.id = :speakerId")
    List<Talk> findBySpeakerId(@Param("speakerId") Long speakerId);
    
    @Query("SELECT MAX(t.orderIndex) FROM Talk t WHERE t.event.id = :eventId")
    Integer findMaxOrderIndexByEventId(@Param("eventId") Long eventId);
    
    @Query("SELECT t.event.id FROM Talk t WHERE t.id = :talkId")
    Long findEventIdByTalkId(@Param("talkId") Long talkId);
}