package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import java.util.List;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/** Use case for reordering talks within an event. */
public interface ReorderTalksUseCase
    extends UseCase<ReorderTalksUseCase.Input, ReorderTalksUseCase.Result> {

  record Input(Long eventId, List<Long> talkIds // Talk IDs in the desired order
      ) {}

  record Result(boolean success, String errorMessage) {
    public static Result createSuccess() {
      return new Result(true, null);
    }

    public static Result createFailure(String errorMessage) {
      return new Result(false, errorMessage);
    }
  }
}
