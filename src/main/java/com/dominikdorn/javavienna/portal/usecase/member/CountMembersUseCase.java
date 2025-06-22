package com.dominikdorn.javavienna.portal.usecase.member;

/**
 * Use case for counting total members
 */
public interface CountMembersUseCase {
    
    /**
     * Count all members
     * @return The total number of members
     */
    int execute();
}