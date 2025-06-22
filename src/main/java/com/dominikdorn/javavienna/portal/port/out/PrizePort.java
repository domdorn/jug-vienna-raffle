package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.*;

import java.util.List;
import java.util.Optional;

/**
 * Port for Prize service operations
 * This defines the interface for interacting with Prize-related functionality
 */
public interface PrizePort {

    /**
     * Get a prize by ID
     */
    Optional<PrizeRecord> getPrizeById(Long id);
    
    /**
     * Find a prize by ID (alias for getPrizeById)
     */
    default Optional<PrizeRecord> findById(Long id) {
        return getPrizeById(id);
    }
    
    /**
     * Get prizes for an event
     */
    List<PrizeRecord> getPrizesForEvent(Long eventId);
    
    /**
     * Find prizes by event ID (alias for getPrizesForEvent)
     */
    default List<PrizeRecord> findByEventId(Long eventId) {
        return getPrizesForEvent(eventId);
    }


    /**
     * Get all prize templates as PrizeTemplateRecord
     */
    List<PrizeTemplateRecord> getAllPrizeTemplateRecords();


    /**
     * Get prize templates by name as PrizeTemplateRecord (partial match)
     */
    List<PrizeTemplateRecord> getPrizeTemplateRecordsByName(String namePattern);



    /**
     * Get a prize template by ID as PrizeTemplateRecord
     */
    Optional<PrizeTemplateRecord> getPrizeTemplateRecordById(Long id);


    /**
     * Create a new prize from a template for an event
     */
    PrizeRecord createPrizeFromTemplateForEvent(Long templateId, Long eventId, String voucherCode);

    /**
     * Save a prize
     */
    PrizeRecord savePrize(PrizeRecord prize);


    /**
     * Save a prize template as PrizeTemplateRecord
     */
    PrizeTemplateRecord savePrizeTemplateRecord(PrizeTemplateRecord prizeTemplate);

    /**
     * Award a prize to a participant
     */
    PrizeRecord awardPrize(PrizeRecord prize, ParticipantRecord participant);

    /**
     * Delete a prize
     */
    void deletePrize(Long prizeId);

    /**
     * Delete a prize template
     */
    void deletePrizeTemplate(Long templateId);
}