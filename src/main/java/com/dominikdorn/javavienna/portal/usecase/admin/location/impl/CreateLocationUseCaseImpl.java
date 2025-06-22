package com.dominikdorn.javavienna.portal.usecase.admin.location.impl;

import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;
import com.dominikdorn.javavienna.portal.port.out.LocationPersistencePort;
import com.dominikdorn.javavienna.portal.usecase.admin.location.CreateLocationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateLocationUseCaseImpl implements CreateLocationUseCase {
    
    private final LocationPersistencePort locationPort;
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate required fields
            if (input.name() == null || input.name().isBlank()) {
                return Result.createFailure("Location name is required");
            }
            
            if (input.city() == null || input.city().isBlank()) {
                return Result.createFailure("City is required");
            }
            
            if (input.country() == null || input.country().isBlank()) {
                return Result.createFailure("Country is required");
            }
            
            // Check if a location with the same Meetup venue ID already exists
            if (input.meetupVenueId() != null && !input.meetupVenueId().isBlank()) {
                var existing = locationPort.findByMeetupVenueId(input.meetupVenueId());
                if (existing.isPresent()) {
                    return Result.createFailure("A location with this Meetup venue ID already exists");
                }
            }
            
            // If this location should be default, unset the current default
            if (input.isDefault()) {
                var currentDefault = locationPort.findDefaultLocation();
                if (currentDefault.isPresent()) {
                    var updated = currentDefault.get().withUpdatedDetails(
                        currentDefault.get().name(),
                        currentDefault.get().address(),
                        currentDefault.get().city(),
                        currentDefault.get().country(),
                        currentDefault.get().postalCode(),
                        currentDefault.get().latitude(),
                        currentDefault.get().longitude(),
                        currentDefault.get().directions(),
                        currentDefault.get().accessNotes(),
                        false
                    );
                    locationPort.save(updated);
                }
            }
            
            // Create the new location
            LocationRecord newLocation = LocationRecord.createNew(
                input.meetupVenueId(),
                input.name(),
                input.address(),
                input.city(),
                input.country(),
                input.postalCode(),
                input.latitude(),
                input.longitude(),
                input.directions(),
                input.accessNotes(),
                input.isDefault()
            );
            
            LocationRecord savedLocation = locationPort.save(newLocation);
            
            return Result.createSuccess(savedLocation);
        } catch (Exception e) {
            return Result.createFailure("Failed to create location: " + e.getMessage());
        }
    }
}