package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Speaker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpeakerRepository extends JpaRepository<Speaker, Long> {
    
    List<Speaker> findByActiveTrue();
    
    List<Speaker> findByActiveFalse();
    
    @Query("SELECT s FROM Speaker s WHERE s.active = true AND " +
           "(LOWER(s.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.company) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.bio) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Speaker> searchActive(@Param("searchTerm") String searchTerm);
    
    Optional<Speaker> findByNameIgnoreCase(String name);
    
    List<Speaker> findByCompanyIgnoreCaseAndActiveTrue(String company);
    
    @Query("SELECT s FROM Speaker s WHERE s.active = true ORDER BY s.name")
    List<Speaker> findAllActiveOrderedByName();
    
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}