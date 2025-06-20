package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;
import com.dominikdorn.javavienna.portal.port.in.LocationApplicationService;
import com.dominikdorn.javavienna.portal.port.out.LocationPersistencePort;
import com.dominikdorn.javavienna.portal.port.out.MeetupApiPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationApplicationServiceImpl implements LocationApplicationService {
    
    private final LocationPersistencePort locationPersistencePort;
    private final MeetupApiPort meetupApiPort;
    
    @Override
    @Transactional
    public LocationRecord saveLocation(LocationRecord location) {
        // If setting as default, unset other defaults
        if (Boolean.TRUE.equals(location.isDefault())) {
            locationPersistencePort.findDefaultLocation().ifPresent(currentDefault -> {
                LocationRecord updated = currentDefault.withUpdatedDetails(
                    currentDefault.name(),
                    currentDefault.address(),
                    currentDefault.city(),
                    currentDefault.country(),
                    currentDefault.postalCode(),
                    currentDefault.latitude(),
                    currentDefault.longitude(),
                    currentDefault.directions(),
                    currentDefault.accessNotes(),
                    false // No longer default
                );
                locationPersistencePort.save(updated);
            });
        }
        
        return locationPersistencePort.save(location);
    }
    
    @Override
    public Optional<LocationRecord> getLocationById(Long id) {
        return locationPersistencePort.findById(id);
    }
    
    @Override
    public Optional<LocationRecord> getLocationByMeetupVenueId(String meetupVenueId) {
        return locationPersistencePort.findByMeetupVenueId(meetupVenueId);
    }
    
    @Override
    public List<LocationRecord> getAllLocations() {
        return locationPersistencePort.findAll();
    }
    
    @Override
    public Optional<LocationRecord> getDefaultLocation() {
        return locationPersistencePort.findDefaultLocation();
    }
    
    @Override
    @Transactional
    public void deleteLocation(Long id) {
        locationPersistencePort.deleteById(id);
    }
    
    @Override
    @Transactional
    public LocationRecord importFromMeetup(String meetupVenueId) {
        // Check if already exists
        Optional<LocationRecord> existing = locationPersistencePort.findByMeetupVenueId(meetupVenueId);
        if (existing.isPresent()) {
            log.info("Location with Meetup venue ID {} already exists", meetupVenueId);
            return existing.get();
        }
        
        // TODO: Implement actual Meetup API call to fetch venue details
        // For now, we'll create a placeholder
        log.warn("Meetup venue import not yet implemented, creating placeholder for venue ID: {}", meetupVenueId);
        
        LocationRecord newLocation = LocationRecord.createNew(
            meetupVenueId,
            "Imported Venue " + meetupVenueId,
            null,
            "Vienna",
            "Austria",
            null,
            null,
            null,
            null,
            null,
            false
        );
        
        return locationPersistencePort.save(newLocation);
    }
    
    @Override
    @Transactional
    public List<LocationRecord> importAvailableFromMeetup() {
        // TODO: Implement actual Meetup API call to fetch all group venues
        log.warn("Meetup venue list import not yet implemented");
        return new ArrayList<>();
    }
    
    @Override
    @Transactional
    public LocationRecord setAsDefault(Long id) {
        LocationRecord location = locationPersistencePort.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + id));
        
        // Unset current default
        locationPersistencePort.findDefaultLocation().ifPresent(currentDefault -> {
            if (!currentDefault.id().equals(id)) {
                LocationRecord updated = currentDefault.withUpdatedDetails(
                    currentDefault.name(),
                    currentDefault.address(),
                    currentDefault.city(),
                    currentDefault.country(),
                    currentDefault.postalCode(),
                    currentDefault.latitude(),
                    currentDefault.longitude(),
                    currentDefault.directions(),
                    currentDefault.accessNotes(),
                    false
                );
                locationPersistencePort.save(updated);
            }
        });
        
        // Set new default
        LocationRecord updated = location.withUpdatedDetails(
            location.name(),
            location.address(),
            location.city(),
            location.country(),
            location.postalCode(),
            location.latitude(),
            location.longitude(),
            location.directions(),
            location.accessNotes(),
            true
        );
        
        return locationPersistencePort.save(updated);
    }
}