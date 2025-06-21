package com.dominikdorn.javavienna.portal.usecase.admin.location.impl;

import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;
import com.dominikdorn.javavienna.portal.port.in.LocationApplicationService;
import com.dominikdorn.javavienna.portal.usecase.admin.location.DisplayLocationListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.location.dto.LocationListAdminViewData;
import com.dominikdorn.javavienna.portal.usecase.admin.location.dto.LocationListAdminViewData.LocationAdminItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DisplayLocationListUseCaseImpl implements DisplayLocationListUseCase {
    
    private final LocationApplicationService locationApplicationService;
    
    public DisplayLocationListUseCaseImpl(LocationApplicationService locationApplicationService) {
        this.locationApplicationService = locationApplicationService;
    }
    
    @Override
    public LocationListAdminViewData execute() {
        List<LocationRecord> locations = locationApplicationService.getAllLocations();
        
        List<LocationAdminItem> locationItems = locations.stream()
            .map(this::toAdminItem)
            .collect(Collectors.toList());
        
        LocationAdminItem defaultLocation = locationApplicationService.getDefaultLocation()
            .map(this::toAdminItem)
            .orElse(null);
        
        return new LocationListAdminViewData(
            locationItems,
            locationItems.size(),
            defaultLocation
        );
    }
    
    private LocationAdminItem toAdminItem(LocationRecord location) {
        return new LocationAdminItem(
            location.id(),
            location.meetupVenueId(),
            location.name(),
            location.address(),
            location.city(),
            location.country(),
            location.postalCode(),
            location.latitude(),
            location.longitude(),
            location.directions(),
            location.accessNotes(),
            location.isDefault() != null && location.isDefault(),
            location.createdAt(),
            location.updatedAt()
        );
    }
}