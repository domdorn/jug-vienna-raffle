package com.dominikdorn.javavienna.portal.usecase.speaker;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerDetailViewData;

/**
 * Use case for displaying detailed speaker information. Returns all data needed to display a single
 * speaker with their talks and career history.
 */
public interface DisplaySpeakerDetailUseCase extends UseCase<Long, SpeakerDetailViewData> {}
