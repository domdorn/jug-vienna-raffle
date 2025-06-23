package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;

import java.util.Optional;
import java.util.UUID;

/**
 * Output port for image persistence operations.
 * This port defines the contract for storing and retrieving image metadata.
 */
public interface ImagePort {
    
    /**
     * Save image metadata to the database
     */
    ImageRecord save(ImageRecord image);
    
    /**
     * Find image by UUID
     */
    Optional<ImageRecord> findByUuid(UUID uuid);
    
    /**
     * Delete image by UUID
     */
    void deleteByUuid(UUID uuid);
    
    /**
     * Update image metadata
     */
    ImageRecord update(ImageRecord image);
}