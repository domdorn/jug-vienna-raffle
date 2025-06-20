package com.dominikdorn.javavienna.portal.adapter.out.persistence;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Location;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.LocationRepository;
import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;
import com.dominikdorn.javavienna.portal.port.out.LocationPersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class LocationPersistenceAdapter implements LocationPersistencePort {
    
    private final LocationRepository locationRepository;
    
    @Override
    public LocationRecord save(LocationRecord location) {
        Location entity;
        
        if (location.id() != null) {
            entity = locationRepository.findById(location.id())
                .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + location.id()));
            updateEntity(entity, location);
        } else {
            entity = new Location();
            updateEntity(entity, location);
        }
        
        Location saved = locationRepository.save(entity);
        return mapToRecord(saved);
    }
    
    @Override
    public Optional<LocationRecord> findById(Long id) {
        return locationRepository.findById(id).map(this::mapToRecord);
    }
    
    @Override
    public Optional<LocationRecord> findByMeetupVenueId(String meetupVenueId) {
        return locationRepository.findByMeetupVenueId(meetupVenueId).map(this::mapToRecord);
    }
    
    @Override
    public List<LocationRecord> findAll() {
        return locationRepository.findAllByOrderByIsDefaultDescNameAsc()
            .stream()
            .map(this::mapToRecord)
            .collect(Collectors.toList());
    }
    
    @Override
    public Optional<LocationRecord> findDefaultLocation() {
        return locationRepository.findByIsDefaultTrue().map(this::mapToRecord);
    }
    
    @Override
    public void deleteById(Long id) {
        locationRepository.deleteById(id);
    }
    
    @Override
    public boolean existsByMeetupVenueId(String meetupVenueId) {
        return locationRepository.existsByMeetupVenueId(meetupVenueId);
    }
    
    private void updateEntity(Location entity, LocationRecord record) {
        entity.setMeetupVenueId(record.meetupVenueId());
        entity.setName(record.name());
        entity.setAddress(record.address());
        entity.setCity(record.city());
        entity.setCountry(record.country());
        entity.setPostalCode(record.postalCode());
        entity.setLatitude(record.latitude());
        entity.setLongitude(record.longitude());
        entity.setDirections(record.directions());
        entity.setAccessNotes(record.accessNotes());
        entity.setIsDefault(record.isDefault());
    }
    
    private LocationRecord mapToRecord(Location entity) {
        return new LocationRecord(
            entity.getId(),
            entity.getMeetupVenueId(),
            entity.getName(),
            entity.getAddress(),
            entity.getCity(),
            entity.getCountry(),
            entity.getPostalCode(),
            entity.getLatitude(),
            entity.getLongitude(),
            entity.getDirections(),
            entity.getAccessNotes(),
            entity.getIsDefault(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}