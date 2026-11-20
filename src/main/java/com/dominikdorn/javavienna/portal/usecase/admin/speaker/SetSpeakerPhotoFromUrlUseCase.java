package com.dominikdorn.javavienna.portal.usecase.admin.speaker;

import java.util.UUID;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Download an external image URL (e.g. an expiring LinkedIn/Meetup photo), store it in the app's own
 * image store via the audited write path, and link it as the speaker's profile photo. Wraps the
 * fetch ({@code ImageFetchPort}) + store ({@code ImageServicePort}) + link ({@link
 * SetSpeakerPhotoUseCase}) steps so inbound adapters (REST controllers, shell) do not re-implement
 * the HTTP download or duplicate the store/link glue.
 */
public interface SetSpeakerPhotoFromUrlUseCase
    extends UseCase<SetSpeakerPhotoFromUrlUseCase.Input, SetSpeakerPhotoFromUrlUseCase.Result> {

  /**
   * @param speakerId the speaker to link the photo to
   * @param url the external image URL to download
   */
  record Input(Long speakerId, String url) {}

  /**
   * @param success whether the photo was stored and linked
   * @param imageUuid the stored image uuid (null on failure)
   * @param width stored image width (null on failure)
   * @param height stored image height (null on failure)
   * @param errorMessage failure reason (null on success)
   */
  record Result(boolean success, UUID imageUuid, Integer width, Integer height, String errorMessage) {
    public static Result ok(UUID imageUuid, Integer width, Integer height) {
      return new Result(true, imageUuid, width, height, null);
    }

    public static Result failure(String errorMessage) {
      return new Result(false, null, null, null, errorMessage);
    }
  }
}
