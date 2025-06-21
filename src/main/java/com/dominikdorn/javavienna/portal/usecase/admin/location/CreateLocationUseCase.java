package com.dominikdorn.javavienna.portal.usecase.admin.location;

import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;

/**
 * Use case for creating a new location.
 */
public interface CreateLocationUseCase {
    
    /**
     * Executes the use case to create a new location.
     * 
     * @param input The input containing location details
     * @return The result of the creation attempt
     */
    Result execute(Input input);
    
    /**
     * Input record for creating a location.
     * 
     * @param meetupVenueId Optional Meetup venue ID
     * @param name The name of the location
     * @param address The street address
     * @param city The city
     * @param country The country
     * @param postalCode The postal/ZIP code
     * @param latitude Optional GPS latitude
     * @param longitude Optional GPS longitude
     * @param directions Optional directions to the venue
     * @param accessNotes Optional accessibility notes
     * @param isDefault Whether this should be the default location
     */
    record Input(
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
        boolean isDefault
    ) {}
    
    /**
     * Result of the create location operation.
     * 
     * @param success Whether the operation was successful
     * @param location The created location if successful
     * @param errorMessage Error message if the operation failed
     */
    record Result(
        boolean success,
        LocationRecord location,
        String errorMessage
    ) {
        /**
         * Create a successful result
         */
        public static Result createSuccess(LocationRecord location) {
            return new Result(true, location, null);
        }
        
        /**
         * Create a failure result
         */
        public static Result createFailure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
}