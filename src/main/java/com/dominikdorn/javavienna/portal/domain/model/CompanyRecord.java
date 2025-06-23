package com.dominikdorn.javavienna.portal.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record CompanyRecord(
    Long id,
    String name,
    String logoUrl,
    UUID logoImageUuid,
    String websiteUrl,
    String description,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    
    /**
     * Create a new company
     */
    public static CompanyRecord createNew(String name, String logoUrl, String websiteUrl, String description) {
        return new CompanyRecord(
            null,
            name,
            logoUrl,
            null,
            websiteUrl,
            description,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
    
    /**
     * Update an existing company
     */
    public CompanyRecord update(String name, String logoUrl, String websiteUrl, String description) {
        return new CompanyRecord(
            this.id,
            name,
            logoUrl,
            this.logoImageUuid,
            websiteUrl,
            description,
            this.createdAt,
            LocalDateTime.now()
        );
    }
}