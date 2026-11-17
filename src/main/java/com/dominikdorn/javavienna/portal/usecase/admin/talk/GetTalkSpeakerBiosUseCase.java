package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import java.util.List;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case returning, for each speaker of a talk, the effective bio to display: the per-talk
 * override if one is set, otherwise the speaker's default bio.
 */
public interface GetTalkSpeakerBiosUseCase
    extends UseCase<Long, List<GetTalkSpeakerBiosUseCase.SpeakerBio>> {

  record SpeakerBio(Long speakerId, String speakerName, String effectiveBio, boolean overridden) {}
}
