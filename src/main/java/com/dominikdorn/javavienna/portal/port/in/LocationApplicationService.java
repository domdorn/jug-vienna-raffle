package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;

import java.util.List;
import java.util.Optional;

/**
 * @deprecated All methods have been replaced by use cases.
 * This interface will be removed in a future version.
 * - Use DisplayLocationListUseCase instead of getAllLocations
 * - Use CreateLocationUseCase instead of saveLocation
 * - Use UpdateLocationUseCase instead of saveLocation for updates
 * - Use DeleteLocationUseCase instead of deleteLocation
 */
@Deprecated
public interface LocationApplicationService {
    
    LocationRecord saveLocation(LocationRecord location);
    
    Optional<LocationRecord> getLocationById(Long id);
    
    Optional<LocationRecord> getLocationByMeetupVenueId(String meetupVenueId);
    
    List<LocationRecord> getAllLocations();
    
    Optional<LocationRecord> getDefaultLocation();
    
    void deleteLocation(Long id);
    
    LocationRecord importFromMeetup(String meetupVenueId);
    
    List<LocationRecord> importAvailableFromMeetup();
    
    LocationRecord setAsDefault(Long id);
}