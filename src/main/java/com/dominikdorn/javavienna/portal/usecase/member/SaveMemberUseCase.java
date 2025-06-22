package com.dominikdorn.javavienna.portal.usecase.member;

import com.dominikdorn.javavienna.portal.domain.model.MemberFormRecord;

/**
 * Use case for saving or updating a member
 */
public interface SaveMemberUseCase {
    
    /**
     * Save or update a member
     * @param memberForm The member form to save
     * @return The saved member form with updated information
     */
    MemberFormRecord execute(MemberFormRecord memberForm);
}