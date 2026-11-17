package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for setting or clearing the per-talk bio override of a speaker on a talk. A blank/null
 * bio clears the override so the speaker's default bio is used again.
 */
public interface SetTalkSpeakerBioUseCase
    extends UseCase<SetTalkSpeakerBioUseCase.Input, SetTalkSpeakerBioUseCase.Result> {

  record Input(Long talkId, Long speakerId, String bio) {}

  record Result(boolean success, boolean cleared, String errorMessage) {
    public static Result wasSet() {
      return new Result(true, false, null);
    }

    public static Result wasCleared() {
      return new Result(true, true, null);
    }

    public static Result failure(String errorMessage) {
      return new Result(false, false, errorMessage);
    }
  }
}
