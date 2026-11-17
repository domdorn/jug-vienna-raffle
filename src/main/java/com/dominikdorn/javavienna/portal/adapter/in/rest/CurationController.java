package com.dominikdorn.javavienna.portal.adapter.in.rest;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import com.dominikdorn.javavienna.portal.usecase.admin.curation.CurateEventUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerPhotoUseCase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dev-only JSON curation API. Active only under the {@code curation} Spring profile and guarded by
 * the {@code X-Curation-Key} header, so it is never exposed in a normal (production) run. Lets
 * sub-agents apply a full event curation payload with one idempotent POST.
 */
@RestController
@RequestMapping("/api/curation")
@Profile("curation")
public class CurationController {

  private static final Logger log = LoggerFactory.getLogger(CurationController.class);

  private final CurateEventUseCase curateEventUseCase;
  private final ImageServicePort imageService;
  private final SetSpeakerPhotoUseCase setSpeakerPhotoUseCase;

  public CurationController(
      CurateEventUseCase curateEventUseCase,
      ImageServicePort imageService,
      SetSpeakerPhotoUseCase setSpeakerPhotoUseCase) {
    this.curateEventUseCase = curateEventUseCase;
    this.imageService = imageService;
    this.setSpeakerPhotoUseCase = setSpeakerPhotoUseCase;
  }

  @Value("${curation.api-key:local-curation-key}")
  private String apiKey;

  /** Body of the curation request; eventId comes from the path. */
  record Body(String description, List<CurateEventUseCase.TalkSpec> talks) {}

  @PostMapping("/events/{eventId}")
  public ResponseEntity<?> curateEvent(
      @PathVariable Long eventId,
      @RequestHeader(value = "X-Curation-Key", required = false) String key,
      @RequestBody Body body) {
    if (!apiKey.equals(key)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing X-Curation-Key");
    }
    CurateEventUseCase.Result result =
        curateEventUseCase.execute(
            new CurateEventUseCase.Request(eventId, body.description(), body.talks()));
    if (!result.success()) {
      return ResponseEntity.badRequest().body(result.errorMessage());
    }
    return ResponseEntity.ok(result.log());
  }

  /** Body for setting a speaker photo from an external image URL. */
  record PhotoBody(String url) {}

  /**
   * Download the image at {@code url} (e.g. a LinkedIn profile photo, whose hosted URL expires),
   * store it in the app's own image store, and link it as the speaker's profile photo. This makes
   * the photo durable instead of depending on the external, expiring URL.
   */
  @PostMapping("/speakers/{speakerId}/photo")
  public ResponseEntity<?> setSpeakerPhoto(
      @PathVariable Long speakerId,
      @RequestHeader(value = "X-Curation-Key", required = false) String key,
      @RequestBody PhotoBody body) {
    if (!apiKey.equals(key)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing X-Curation-Key");
    }
    if (body.url() == null || body.url().isBlank()) {
      return ResponseEntity.badRequest().body("url is required");
    }
    try {
      HttpResponse<byte[]> response =
          HttpClient.newHttpClient()
              .send(
                  HttpRequest.newBuilder(URI.create(body.url().trim()))
                      .header(
                          "User-Agent",
                          "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36"
                              + " (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
                      .build(),
                  HttpResponse.BodyHandlers.ofByteArray());
      if (response.statusCode() != 200 || response.body().length == 0) {
        return ResponseEntity.badRequest()
            .body("Could not download image (HTTP " + response.statusCode() + ")");
      }
      String contentType =
          response.headers().firstValue("content-type").filter(ct -> ct.startsWith("image/")).orElse("image/jpeg");

      ImageRecord image =
          imageService.uploadImage(
              new ByteArrayInputStream(response.body()),
              "speaker-" + speakerId + "." + contentType.substring(contentType.indexOf('/') + 1),
              contentType,
              "curation");

      SetSpeakerPhotoUseCase.Result result =
          setSpeakerPhotoUseCase.execute(
              new SetSpeakerPhotoUseCase.Input(speakerId, image.uuid()));
      if (!result.success()) {
        return ResponseEntity.badRequest().body(result.errorMessage());
      }
      return ResponseEntity.ok(
          "linked image " + image.uuid() + " (" + image.width() + "x" + image.height()
              + ") to speaker #" + speakerId);
    } catch (Exception e) {
      log.error("Failed to set speaker {} photo from {}", speakerId, body.url(), e);
      return ResponseEntity.badRequest().body("Failed: " + e.getMessage());
    }
  }
}
