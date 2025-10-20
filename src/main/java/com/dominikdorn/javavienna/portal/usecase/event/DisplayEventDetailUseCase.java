package com.dominikdorn.javavienna.portal.usecase.event;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventDetailViewData;

/**
 * Use case for displaying detailed event information. Returns all data needed to display a single
 * event with its talks and speakers.
 */
public interface DisplayEventDetailUseCase extends UseCase<Long, EventDetailViewData> {}
