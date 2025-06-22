package com.dominikdorn.javavienna.portal.usecase.member;

/**
 * Use case for deleting a member
 */
public interface DeleteMemberUseCase {
    
    /**
     * Delete a member by ID
     * @param id The member ID to delete
     */
    void execute(Long id);
}