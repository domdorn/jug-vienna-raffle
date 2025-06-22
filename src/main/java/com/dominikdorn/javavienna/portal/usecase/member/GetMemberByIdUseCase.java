package com.dominikdorn.javavienna.portal.usecase.member;

import com.dominikdorn.javavienna.portal.domain.model.MemberFormRecord;

import java.util.Optional;

/**
 * Use case for retrieving a member by their ID
 */
public interface GetMemberByIdUseCase {
    
    /**
     * Get a member form by ID
     * @param id The member ID
     * @return The member form if found, empty otherwise
     */
    Optional<MemberFormRecord> execute(Long id);
}