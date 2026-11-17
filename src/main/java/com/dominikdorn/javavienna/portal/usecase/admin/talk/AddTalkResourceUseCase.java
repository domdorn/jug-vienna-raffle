package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;

/** Use case for adding a single resource (slides, code or video) to an existing talk. */
public interface AddTalkResourceUseCase
    extends UseCase<AddTalkResourceUseCase.Input, AddTalkResourceUseCase.Result> {

  record Input(
      Long talkId, TalkResourceRecord.ResourceType resourceType, String url, String title) {}

  record Result(boolean success, TalkResourceRecord resource, String errorMessage) {
    public static Result createSuccess(TalkResourceRecord resource) {
      return new Result(true, resource, null);
    }

    public static Result createFailure(String errorMessage) {
      return new Result(false, null, errorMessage);
    }
  }
}
