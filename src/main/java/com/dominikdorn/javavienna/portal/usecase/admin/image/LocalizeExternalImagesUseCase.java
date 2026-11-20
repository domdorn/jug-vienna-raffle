package com.dominikdorn.javavienna.portal.usecase.admin.image;

import java.util.List;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Localize ("re-host") speaker profile photos and company logos that still point at a third-party
 * host (github.com avatars, secure.meetupstatic.com, media.licdn.com, …). For each entity whose
 * image field holds an external URL but has no local image yet, the external image is downloaded
 * once and stored in the app's own image store, then the entity is linked to that local image via
 * the existing audited write path (so a domain event is published).
 *
 * <p>Idempotent: an entity that already has a local image is skipped, so the command is safe to
 * re-run. LinkedIn photos ({@code media.licdn.com}) are skipped by default — they are PII, their
 * hosted URLs carry expiry tokens, and scraping them is ToS-sensitive; they are only fetched when
 * {@link Input#includeLinkedIn()} is set.
 */
public interface LocalizeExternalImagesUseCase
    extends UseCase<LocalizeExternalImagesUseCase.Input, LocalizeExternalImagesUseCase.Result> {

  /** Which kinds of entity to process. */
  enum Scope {
    SPEAKERS,
    COMPANIES,
    BOTH
  }

  /**
   * @param scope which entity kinds to process
   * @param dryRun when true, report what would happen but write nothing
   * @param includeLinkedIn when true, also fetch {@code media.licdn.com} photos (PII; off by
   *     default)
   * @param limit optional cap on how many images to fetch (null = no cap); useful for a cautious
   *     first run
   */
  record Input(Scope scope, boolean dryRun, boolean includeLinkedIn, Integer limit) {}

  /** Outcome of one candidate. */
  enum Outcome {
    LOCALIZED,
    WOULD_LOCALIZE,
    SKIPPED_ALREADY_LOCAL,
    SKIPPED_NO_URL,
    SKIPPED_LINKEDIN,
    FAILED
  }

  /**
   * @param kind "speaker" or "company"
   * @param entityId the entity id
   * @param name the entity's display name (for the log)
   * @param sourceUrl the external URL considered
   * @param outcome what happened
   * @param detail extra info (new image uuid, failure reason, …); may be null
   */
  record Item(
      String kind, Long entityId, String name, String sourceUrl, Outcome outcome, String detail) {}

  record Result(List<Item> items) {
    public long count(Outcome outcome) {
      return items.stream().filter(i -> i.outcome() == outcome).count();
    }
  }
}
