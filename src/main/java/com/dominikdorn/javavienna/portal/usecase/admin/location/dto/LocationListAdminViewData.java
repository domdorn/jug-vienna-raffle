package com.dominikdorn.javavienna.portal.usecase.admin.location.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * DTO for displaying a list of locations in the admin interface.
 */
public record LocationListAdminViewData(
    List<LocationAdminItem> locations,
    int totalLocations,
    LocationAdminItem defaultLocation
) {
    
    /**
     * Represents a single location item in the admin list view.
     */
    public record LocationAdminItem(
        Long id,
        String meetupVenueId,
        String name,
        String address,
        String city,
        String country,
        String postalCode,
        Double latitude,
        Double longitude,
        String directions,
        String accessNotes,
        boolean isDefault,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
    ) {
        /**
         * Get the full address as a single string
         */
        public String getFullAddress() {
            StringBuilder sb = new StringBuilder();
            if (address != null && !address.isEmpty()) {
                sb.append(address);
            }
            if (city != null && !city.isEmpty()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(city);
            }
            if (postalCode != null && !postalCode.isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(postalCode);
            }
            if (country != null && !country.isEmpty()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(country);
            }
            return sb.toString();
        }
        
        /**
         * Check if the location has coordinates
         */
        public boolean hasCoordinates() {
            return latitude != null && longitude != null;
        }
        
        /**
         * Check if the location has a Meetup venue ID
         */
        public boolean hasMeetupId() {
            return meetupVenueId != null && !meetupVenueId.isBlank();
        }
    }
}