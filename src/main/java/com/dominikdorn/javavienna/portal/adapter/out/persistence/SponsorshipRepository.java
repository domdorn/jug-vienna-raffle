package com.dominikdorn.javavienna.portal.adapter.out.persistence;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Sponsorship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SponsorshipRepository extends JpaRepository<Sponsorship, Long> {
    
    List<Sponsorship> findByCompanyIdOrderByFromDateDesc(Long companyId);
    
    @Query("SELECT s FROM Sponsorship s WHERE s.company.id = :companyId " +
           "AND (s.fromDate IS NULL OR s.fromDate <= :date) " +
           "AND (s.toDate IS NULL OR s.toDate >= :date)")
    List<Sponsorship> findActiveByCompanyIdAndDate(@Param("companyId") Long companyId, @Param("date") LocalDate date);
    
    @Query("SELECT s FROM Sponsorship s WHERE " +
           "(s.fromDate IS NULL OR s.fromDate <= CURRENT_DATE) " +
           "AND (s.toDate IS NULL OR s.toDate >= CURRENT_DATE) " +
           "ORDER BY s.company.name")
    List<Sponsorship> findCurrentSponsors();
    
    @Query("SELECT s FROM Sponsorship s WHERE " +
           "s.toDate IS NOT NULL AND s.toDate < CURRENT_DATE " +
           "ORDER BY s.toDate DESC, s.company.name")
    List<Sponsorship> findPastSponsors();
    
    @Query("SELECT DISTINCT s.company.id FROM Sponsorship s")
    List<Long> findAllSponsoredCompanyIds();
}