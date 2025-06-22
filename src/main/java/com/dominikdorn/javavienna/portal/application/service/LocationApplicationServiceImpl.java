package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;
import com.dominikdorn.javavienna.portal.port.in.LocationApplicationService;
import com.dominikdorn.javavienna.portal.port.out.LocationPersistencePort;
import com.dominikdorn.javavienna.portal.port.out.MeetupApiPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

}