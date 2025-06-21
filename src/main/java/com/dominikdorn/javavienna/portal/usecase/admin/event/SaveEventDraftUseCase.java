package com.dominikdorn.javavienna.portal.usecase.admin.event;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for saving an event draft.
 */
public interface SaveEventDraftUseCase extends UseCase<EventDraftRecord, EventDraftRecord> {
}