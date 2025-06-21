package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.dto.TalkListAdminViewData;

/**
 * Use case for displaying the list of talks for an event in the admin interface.
 * Provides aggregated data including speaker information.
 */
public interface DisplayTalkListUseCase extends UseCase<DisplayTalkListUseCase.Input, TalkListAdminViewData> {
    
    record Input(
        Long eventId
    ) {}
}