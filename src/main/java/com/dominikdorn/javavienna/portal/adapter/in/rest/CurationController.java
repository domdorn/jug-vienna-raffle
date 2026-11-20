package com.dominikdorn.javavienna.portal.adapter.in.rest;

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

import com.dominikdorn.javavienna.portal.usecase.admin.curation.CurateEventUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerPhotoFromUrlUseCase;

/**
 * Dev-only JSON curation API. Active only under the {@code curation} Spring profile and guarded by
 * the {@code X-Curation-Key} header, so it is never exposed in a normal (production) run. Lets
 * sub-agents apply a full event curation payload with one idempotent POST.
 */
@RestController
@RequestMapping("/api/curation")
@Profile("curation")
public class CurationController {

  private final CurateEventUseCase curateEventUseCase;
  private final SetSpeakerPhotoFromUrlUseCase setSpeakerPhotoFromUrlUseCase;

  public CurationController(
      CurateEventUseCase curateEventUseCase,
      SetSpeakerPhotoFromUrlUseCase setSpeakerPhotoFromUrlUseCase) {
    this.curateEventUseCase = curateEventUseCase;
    this.setSpeakerPhotoFromUrlUseCase = setSpeakerPhotoFromUrlUseCase;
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
    SetSpeakerPhotoFromUrlUseCase.Result result =
        setSpeakerPhotoFromUrlUseCase.execute(
            new SetSpeakerPhotoFromUrlUseCase.Input(speakerId, body.url()));
    if (!result.success()) {
      return ResponseEntity.badRequest().body(result.errorMessage());
    }
    return ResponseEntity.ok(
        "linked image " + result.imageUuid() + " (" + result.width() + "x" + result.height()
            + ") to speaker #" + speakerId);
  }
}
