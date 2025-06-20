package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.SpeakerBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpeakerBadgeRepository extends JpaRepository<SpeakerBadge, Long> {
    
    Optional<SpeakerBadge> findByName(String name);
    
    boolean existsByName(String name);
    
    boolean existsByNameAndIdNot(String name, Long id);
    
    @Query("SELECT b FROM SpeakerBadge b ORDER BY b.name")
    List<SpeakerBadge> findAllOrderByName();
    
    @Query("SELECT b FROM SpeakerBadge b JOIN b.speakers s WHERE s.id = :speakerId")
    List<SpeakerBadge> findBySpeakerId(@Param("speakerId") Long speakerId);
}