package com.vaadin.demo.application.adapter.out.persistence.repository;

import com.vaadin.demo.application.adapter.out.persistence.data.Talk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TalkRepository extends JpaRepository<Talk, Long> {
    
    List<Talk> findByEventDraftIdOrderByOrderIndex(Long eventDraftId);
    
    @Query("SELECT t FROM Talk t LEFT JOIN FETCH t.speakers WHERE t.eventDraft.id = :eventDraftId ORDER BY t.orderIndex")
    List<Talk> findByEventDraftIdWithSpeakers(@Param("eventDraftId") Long eventDraftId);
    
    @Query("SELECT t FROM Talk t JOIN t.speakers s WHERE s.id = :speakerId")
    List<Talk> findBySpeakerId(@Param("speakerId") Long speakerId);
    
    @Query("SELECT MAX(t.orderIndex) FROM Talk t WHERE t.eventDraft.id = :eventDraftId")
    Integer findMaxOrderIndexByEventDraftId(@Param("eventDraftId") Long eventDraftId);
}