package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {
    
    Optional<Location> findByMeetupVenueId(String meetupVenueId);
    
    List<Location> findAllByOrderByIsDefaultDescNameAsc();
    
    Optional<Location> findByIsDefaultTrue();
    
    boolean existsByMeetupVenueId(String meetupVenueId);
}