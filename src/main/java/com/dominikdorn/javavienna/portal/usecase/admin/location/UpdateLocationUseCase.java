package com.dominikdorn.javavienna.portal.usecase.admin.location;

import com.dominikdorn.javavienna.portal.domain.model.LocationRecord;

/**
 * Use case for updating an existing location.
 */
public interface UpdateLocationUseCase {
    
    /**
     * Executes the use case to update an existing location.
     * 
     * @param input The input containing updated location details
     * @return The result of the update attempt
     */
    Result execute(Input input);
    
    /**
     * Input record for updating a location.
     * 
     * @param locationId The ID of the location to update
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
        Long locationId,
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
     * Result of the update location operation.
     * 
     * @param success Whether the operation was successful
     * @param location The updated location if successful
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
        public static Result updateSuccess(LocationRecord location) {
            return new Result(true, location, null);
        }
        
        /**
         * Create a failure result
         */
        public static Result updateFailure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
}