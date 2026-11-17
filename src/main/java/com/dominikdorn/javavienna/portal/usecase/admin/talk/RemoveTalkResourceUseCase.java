package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/** Use case for removing a single talk resource by its id. */
public interface RemoveTalkResourceUseCase
    extends UseCase<RemoveTalkResourceUseCase.Input, RemoveTalkResourceUseCase.Result> {

  record Input(Long resourceId) {}

  record Result(boolean success, String errorMessage) {
    public static Result createSuccess() {
      return new Result(true, null);
    }

    public static Result createFailure(String errorMessage) {
      return new Result(false, errorMessage);
    }
  }
}
