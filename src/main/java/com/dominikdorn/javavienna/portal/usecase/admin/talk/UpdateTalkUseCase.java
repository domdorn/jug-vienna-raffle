package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;

/** Use case for updating an existing talk. */
public interface UpdateTalkUseCase
    extends UseCase<UpdateTalkUseCase.Input, UpdateTalkUseCase.Result> {

  /**
   * @param resources the talk resources to persist; {@code null} keeps the existing resources
   *     untouched, a non-null list replaces them.
   */
  record Input(
      Long id,
      String title,
      String description,
      List<Long> speakerIds,
      List<TalkResourceRecord> resources) {}

  record Result(boolean success, TalkRecord talk, String errorMessage) {
    public static Result createSuccess(TalkRecord talk) {
      return new Result(true, talk, null);
    }

    public static Result createFailure(String errorMessage) {
      return new Result(false, null, errorMessage);
    }
  }
}
