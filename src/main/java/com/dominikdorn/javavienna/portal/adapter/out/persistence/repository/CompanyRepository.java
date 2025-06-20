package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    
    Optional<Company> findByName(String name);
    
    List<Company> findByNameContainingIgnoreCaseOrderByName(String searchTerm);
    
    @Query("SELECT c FROM Company c ORDER BY c.name")
    List<Company> findAllOrderByName();
    
    @Query("SELECT DISTINCT c FROM Company c " +
           "JOIN c.speakerCompanies sc " +
           "WHERE sc.speaker.id = :speakerId " +
           "ORDER BY sc.startDate DESC")
    List<Company> findBySpeakerId(@Param("speakerId") Long speakerId);
}