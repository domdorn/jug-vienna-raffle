package com.dominikdorn.javavienna.portal.usecase.admin.location.impl;

import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;
import com.dominikdorn.javavienna.portal.port.in.LocationApplicationService;
import com.dominikdorn.javavienna.portal.usecase.admin.location.UpdateLocationUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UpdateLocationUseCaseImpl implements UpdateLocationUseCase {
    
    private final LocationApplicationService locationApplicationService;
    
    public UpdateLocationUseCaseImpl(LocationApplicationService locationApplicationService) {
        this.locationApplicationService = locationApplicationService;
    }
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.locationId() == null) {
                return Result.updateFailure("Location ID is required");
            }
            
            if (input.name() == null || input.name().isBlank()) {
                return Result.updateFailure("Location name is required");
            }
            
            if (input.city() == null || input.city().isBlank()) {
                return Result.updateFailure("City is required");
            }
            
            if (input.country() == null || input.country().isBlank()) {
                return Result.updateFailure("Country is required");
            }
            
            // Find the location to update
            var locationOpt = locationApplicationService.getLocationById(input.locationId());
            if (locationOpt.isEmpty()) {
                return Result.updateFailure("Location not found");
            }
            
            LocationRecord existingLocation = locationOpt.get();
            
            // If this location should be default, unset the current default (if different)
            if (input.isDefault()) {
                var currentDefault = locationApplicationService.getDefaultLocation();
                if (currentDefault.isPresent() && !currentDefault.get().id().equals(input.locationId())) {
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
                    locationApplicationService.saveLocation(updated);
                }
            }
            
            // Update the location
            LocationRecord updatedLocation = existingLocation.withUpdatedDetails(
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
            
            LocationRecord savedLocation = locationApplicationService.saveLocation(updatedLocation);
            
            return Result.updateSuccess(savedLocation);
        } catch (Exception e) {
            return Result.updateFailure("Failed to update location: " + e.getMessage());
        }
    }
}