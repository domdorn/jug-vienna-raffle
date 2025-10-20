package com.dominikdorn.javavienna.portal.port.out;

import java.util.List;
import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;

public interface LocationPersistencePort {

  LocationRecord save(LocationRecord location);

  Optional<LocationRecord> findById(Long id);

  Optional<LocationRecord> findByMeetupVenueId(String meetupVenueId);

  List<LocationRecord> findAll();

  Optional<LocationRecord> findDefaultLocation();

  void deleteById(Long id);

  boolean existsByMeetupVenueId(String meetupVenueId);
}
