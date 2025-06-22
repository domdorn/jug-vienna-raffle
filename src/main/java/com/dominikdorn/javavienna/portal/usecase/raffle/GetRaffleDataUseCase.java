package com.dominikdorn.javavienna.portal.usecase.raffle;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.raffle.dto.RaffleDataViewData;

/**
 * Use case for retrieving all data needed for the raffle view in a single call.
 * This includes event details, eligible participants, and available prizes.
 */
public interface GetRaffleDataUseCase extends UseCase<GetRaffleDataUseCase.Input, RaffleDataViewData> {
    
    /**
     * Input for getting raffle data.
     * @param eventId the ID of the event to load raffle data for
     */
    record Input(
        Long eventId
    ) {}
}