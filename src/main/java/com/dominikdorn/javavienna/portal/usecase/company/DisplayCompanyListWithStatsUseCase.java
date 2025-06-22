package com.dominikdorn.javavienna.portal.usecase.company;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.company.dto.CompanyListWithStatsViewData;

/**
 * Use case for displaying companies with their statistics (talk counts, speaker counts, etc).
 */
public interface DisplayCompanyListWithStatsUseCase extends UseCase<DisplayCompanyListWithStatsUseCase.Input, CompanyListWithStatsViewData> {
    
    /**
     * Input for displaying company list with stats.
     * @param filterSponsorsOnly if true, only show companies that are or were sponsors
     */
    record Input(
        boolean filterSponsorsOnly
    ) {}
}