package com.dominikdorn.javavienna.portal.usecase.company;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyCardsWithSpeakersViewData;

/**
 * Use case for displaying company cards with their current speakers and talk counts.
 * This provides all data needed for the companies list view in a single call.
 */
public interface DisplayCompanyCardsWithSpeakersUseCase extends UseCase<DisplayCompanyCardsWithSpeakersUseCase.Input, CompanyCardsWithSpeakersViewData> {
    
    /**
     * Input for displaying company cards.
     * @param filterSponsorsOnly if true, only show companies that are or were sponsors
     */
    record Input(
        boolean filterSponsorsOnly
    ) {}
}