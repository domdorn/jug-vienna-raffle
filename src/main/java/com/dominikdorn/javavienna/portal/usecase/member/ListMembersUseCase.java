package com.dominikdorn.javavienna.portal.usecase.member;

import com.dominikdorn.javavienna.portal.domain.model.MemberFilter;
import com.dominikdorn.javavienna.portal.domain.model.MemberFormRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Use case for listing members with pagination and optional filtering
 */
public interface ListMembersUseCase {
    
    /**
     * List all members with pagination
     * @param pageable Pagination information
     * @return Page of member forms
     */
    Page<MemberFormRecord> execute(Pageable pageable);
    
    /**
     * List filtered members with pagination
     * @param pageable Pagination information
     * @param filter Filter criteria
     * @return Page of member forms matching the filter
     */
    Page<MemberFormRecord> execute(Pageable pageable, MemberFilter filter);
}