package com.dominikdorn.javavienna.portal.usecase.admin.speaker;

import java.util.UUID;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/** Use case for linking an already-stored image (by uuid) as a speaker's profile photo. */
public interface SetSpeakerPhotoUseCase
    extends UseCase<SetSpeakerPhotoUseCase.Input, SetSpeakerPhotoUseCase.Result> {

  record Input(Long speakerId, UUID imageUuid) {}

  record Result(boolean success, String errorMessage) {
    public static Result ok() {
      return new Result(true, null);
    }

    public static Result failure(String errorMessage) {
      return new Result(false, errorMessage);
    }
  }
}
