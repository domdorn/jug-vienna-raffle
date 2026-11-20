package com.dominikdorn.javavienna.portal.usecase.admin.speaker.impl;

import java.io.ByteArrayInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import com.dominikdorn.javavienna.portal.port.out.ImageFetchPort;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerPhotoFromUrlUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerPhotoUseCase;

@Service
public class SetSpeakerPhotoFromUrlUseCaseImpl implements SetSpeakerPhotoFromUrlUseCase {

  private static final Logger log = LoggerFactory.getLogger(SetSpeakerPhotoFromUrlUseCaseImpl.class);

  private final ImageFetchPort imageFetchPort;
  private final ImageServicePort imageService;
  private final SetSpeakerPhotoUseCase setSpeakerPhotoUseCase;

  public SetSpeakerPhotoFromUrlUseCaseImpl(
      ImageFetchPort imageFetchPort,
      ImageServicePort imageService,
      SetSpeakerPhotoUseCase setSpeakerPhotoUseCase) {
    this.imageFetchPort = imageFetchPort;
    this.imageService = imageService;
    this.setSpeakerPhotoUseCase = setSpeakerPhotoUseCase;
  }

  @Override
  public Result execute(Input input) {
    if (input.speakerId() == null) {
      return Result.failure("speakerId is required");
    }
    if (input.url() == null || input.url().isBlank()) {
      return Result.failure("url is required");
    }
    return switch (imageFetchPort.fetch(input.url().trim())) {
      case ImageFetchPort.FetchFailed f -> Result.failure("Could not download image: " + f.reason());
      case ImageFetchPort.Fetched ok -> store(input.speakerId(), ok);
    };
  }

  private Result store(Long speakerId, ImageFetchPort.Fetched fetched) {
    try {
      String ext = fetched.contentType().substring(fetched.contentType().indexOf('/') + 1);
      ImageRecord image =
          imageService.uploadImage(
              new ByteArrayInputStream(fetched.bytes()),
              "speaker-" + speakerId + "." + ext,
              fetched.contentType(),
              "set-speaker-photo-from-url");
      SetSpeakerPhotoUseCase.Result linked =
          setSpeakerPhotoUseCase.execute(new SetSpeakerPhotoUseCase.Input(speakerId, image.uuid()));
      if (!linked.success()) {
        return Result.failure(linked.errorMessage());
      }
      return Result.ok(image.uuid(), image.width(), image.height());
    } catch (Exception e) {
      log.warn("Set-speaker-photo-from-url: fetched but could not store for speaker {}: {}",
          speakerId, e.getMessage());
      return Result.failure("store failed: " + e.getMessage());
    }
  }
}
