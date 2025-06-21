package com.dominikdorn.javavienna.portal.usecase.speaker;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.VoidInput;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerListViewData;

/**
 * Use case for displaying the list of all active speakers.
 * Returns data optimized for the speakers grid view.
 */
public interface DisplaySpeakerListUseCase extends UseCase<VoidInput, SpeakerListViewData> {
}