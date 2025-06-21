package com.dominikdorn.javavienna.portal.usecase.admin.event;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;

import java.util.Optional;

/**
 * Use case for getting an event draft by ID.
 */
public interface GetEventDraftByIdUseCase extends UseCase<Long, Optional<EventDraftRecord>> {
}