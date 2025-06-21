package com.dominikdorn.javavienna.portal.usecase.admin.location.impl;

import com.dominikdorn.javavienna.portal.port.in.LocationApplicationService;
import com.dominikdorn.javavienna.portal.usecase.admin.location.DeleteLocationUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeleteLocationUseCaseImpl implements DeleteLocationUseCase {
    
    private final LocationApplicationService locationApplicationService;
    
    public DeleteLocationUseCaseImpl(LocationApplicationService locationApplicationService) {
        this.locationApplicationService = locationApplicationService;
    }
    
    @Override
    public Result execute(Input input) {
        try {
            // Validate input
            if (input.locationId() == null) {
                return Result.deleteFailure("Location ID is required");
            }
            
            // Check if the location exists
            var locationOpt = locationApplicationService.getLocationById(input.locationId());
            if (locationOpt.isEmpty()) {
                return Result.deleteFailure("Location not found");
            }
            
            var location = locationOpt.get();
            
            // Check if this is the default location
            if (location.isDefault() != null && location.isDefault()) {
                return Result.deleteFailure("Cannot delete the default location. Please set another location as default first.");
            }
            
            // TODO: Check if location is being used by any events
            // This would require a check with EventApplicationService or EventPort
            // For now, we'll proceed with deletion
            
            // Delete the location
            locationApplicationService.deleteLocation(input.locationId());
            
            return Result.deleteSuccess();
        } catch (Exception e) {
            return Result.deleteFailure("Failed to delete location: " + e.getMessage());
        }
    }
}