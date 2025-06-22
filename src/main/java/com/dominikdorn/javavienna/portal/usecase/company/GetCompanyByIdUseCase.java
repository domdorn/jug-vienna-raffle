package com.dominikdorn.javavienna.portal.usecase.company;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for retrieving a company by its ID.
 */
public interface GetCompanyByIdUseCase extends UseCase<GetCompanyByIdUseCase.Input, CompanyRecord> {
    
    /**
     * Input for getting a company by ID.
     * @param companyId the ID of the company to retrieve
     */
    record Input(
        Long companyId
    ) {}
}