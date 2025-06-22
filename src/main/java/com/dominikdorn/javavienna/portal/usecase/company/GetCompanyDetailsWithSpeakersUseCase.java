package com.dominikdorn.javavienna.portal.usecase.company;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyDetailsWithSpeakersViewData;

/**
 * Use case for retrieving company details with all current and past speakers.
 * This provides all data needed for the company detail dialog in a single call.
 */
public interface GetCompanyDetailsWithSpeakersUseCase extends UseCase<GetCompanyDetailsWithSpeakersUseCase.Input, CompanyDetailsWithSpeakersViewData> {
    
    /**
     * Input for getting company details.
     * @param companyId the ID of the company to retrieve
     */
    record Input(
        Long companyId
    ) {}
}