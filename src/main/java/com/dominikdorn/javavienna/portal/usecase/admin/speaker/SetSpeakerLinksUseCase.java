package com.dominikdorn.javavienna.portal.usecase.admin.speaker;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Set a speaker's social links (LinkedIn / Twitter / GitHub / website) without touching the rest of
 * the profile. Each field is applied only when provided (non-null); a null field leaves the current
 * value unchanged — a partial, additive update, unlike {@code UpdateSpeakerUseCase} which replaces
 * every field.
 */
public interface SetSpeakerLinksUseCase
    extends UseCase<SetSpeakerLinksUseCase.Input, SetSpeakerLinksUseCase.Result> {

  record Input(
      Long speakerId,
      String linkedinUrl,
      String twitterHandle,
      String githubHandle,
      String websiteUrl) {}

  record Result(boolean success, String errorMessage) {
    public static Result ok() {
      return new Result(true, null);
    }

    public static Result failure(String errorMessage) {
      return new Result(false, errorMessage);
    }
  }
}
