package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.SpeakerCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SpeakerCompanyRepository extends JpaRepository<SpeakerCompany, Long> {
    
    List<SpeakerCompany> findBySpeakerIdOrderByStartDateDesc(Long speakerId);
    
    List<SpeakerCompany> findByCompanyIdOrderByStartDateDesc(Long companyId);
    
    @Query("SELECT sc FROM SpeakerCompany sc WHERE sc.speaker.id = :speakerId AND sc.current = true")
    Optional<SpeakerCompany> findCurrentBySpeakerId(@Param("speakerId") Long speakerId);
    
    @Query("SELECT sc FROM SpeakerCompany sc " +
           "WHERE sc.speaker.id = :speakerId " +
           "AND (sc.startDate IS NULL OR sc.startDate <= :date) " +
           "AND (sc.endDate IS NULL OR sc.endDate >= :date)")
    Optional<SpeakerCompany> findBySpeakerIdAndDate(@Param("speakerId") Long speakerId, 
                                                    @Param("date") LocalDate date);
    
    @Query("SELECT sc FROM SpeakerCompany sc " +
           "JOIN FETCH sc.speaker " +
           "WHERE sc.company.id = :companyId " +
           "AND sc.current = true " +
           "ORDER BY sc.speaker.name")
    List<SpeakerCompany> findCurrentByCompanyId(@Param("companyId") Long companyId);
}