package com.dominikdorn.javavienna.portal.usecase.admin.curation;

import java.util.List;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Applies a full curation payload to one event, idempotently: sets the (cleaned) event
 * description, and for each talk creates-or-updates it (matched by title), finds-or-creates its
 * speakers, replaces its resources, and sets each speaker's per-talk bio. Re-running with the same
 * payload converges to the same state (no duplicate talks/speakers/resources).
 */
public interface CurateEventUseCase
    extends UseCase<CurateEventUseCase.Request, CurateEventUseCase.Result> {

  record Request(Long eventId, String description, List<TalkSpec> talks) {}

  record TalkSpec(
      String title,
      String description,
      Integer order,
      List<SpeakerSpec> speakers,
      List<ResourceSpec> resources) {}

  record SpeakerSpec(
      String name,
      String githubHandle,
      String linkedinUrl,
      String twitterHandle,
      String websiteUrl,
      String bio) {}

  record ResourceSpec(String type, String url, String title) {}

  record Result(boolean success, String errorMessage, List<String> log) {
    public static Result ok(List<String> log) {
      return new Result(true, null, log);
    }

    public static Result failure(String errorMessage) {
      return new Result(false, errorMessage, List.of());
    }
  }
}
