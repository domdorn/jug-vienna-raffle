package com.dominikdorn.javavienna.portal.usecase.event;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;

import java.util.List;

/**
 * Use case for getting all events sorted by date.
 * Used by CompanyDetailDialog to check if talks happened during employment periods.
 */
public interface GetAllEventsSortedUseCase extends UseCase<Void, List<EventDraftRecord>> {
}