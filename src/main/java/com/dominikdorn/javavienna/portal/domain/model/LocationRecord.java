package com.dominikdorn.javavienna.portal.domain.model;

import java.time.OffsetDateTime;

/**
 * Domain record representing a venue/location for events
 */
public record LocationRecord(
    Long id,
    String meetupVenueId,      // Meetup's venue ID
    String name,               // Venue name
    String address,            // Street address
    String city,               // City
    String country,            // Country
    String postalCode,         // Postal/ZIP code
    Double latitude,           // GPS latitude
    Double longitude,          // GPS longitude
    String directions,         // How to find/reach the venue
    String accessNotes,        // Accessibility notes
    Boolean isDefault,         // If this is the default venue
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
    /**
     * Create a new location record
     */
    public static LocationRecord createNew(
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
            Boolean isDefault) {
        return new LocationRecord(
            null,
            meetupVenueId,
            name,
            address,
            city,
            country,
            postalCode,
            latitude,
            longitude,
            directions,
            accessNotes,
            isDefault,
            OffsetDateTime.now(),
            OffsetDateTime.now()
        );
    }
    
    /**
     * Get the full address as a single string
     */
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();
        if (address != null && !address.isEmpty()) {
            sb.append(address);
        }
        if (postalCode != null && !postalCode.isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(postalCode);
        }
        if (city != null && !city.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(city);
        }
        if (country != null && !country.isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(country);
        }
        return sb.toString();
    }
    
    /**
     * Update location details
     */
    public LocationRecord withUpdatedDetails(
            String name,
            String address,
            String city,
            String country,
            String postalCode,
            Double latitude,
            Double longitude,
            String directions,
            String accessNotes,
            Boolean isDefault) {
        return new LocationRecord(
            this.id,
            this.meetupVenueId,
            name,
            address,
            city,
            country,
            postalCode,
            latitude,
            longitude,
            directions,
            accessNotes,
            isDefault,
            this.createdAt,
            OffsetDateTime.now()
        );
    }
}