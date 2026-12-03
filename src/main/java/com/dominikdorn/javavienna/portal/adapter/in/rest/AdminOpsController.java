package com.dominikdorn.javavienna.portal.adapter.in.rest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Input;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Item;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Outcome;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Result;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Scope;
import com.dominikdorn.javavienna.portal.usecase.admin.company.ManageSpeakerCompanyUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerLinksUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerPhotoFromUrlUseCase;

import java.time.LocalDate;

/**
 * Always-on operator REST API ({@code /api/admin/**}) so operators can {@code curl} the running app
 * instead of booting a Spring Shell session. Thin inbound adapter: it only authenticates the ops
 * key and maps request/response shapes — all behaviour lives in the use cases.
 *
 * <p><b>Auth:</b> header {@code X-Ops-Key} must match {@code curation.api-key} (default
 * {@code local-curation-key}, override via env {@code CURATION_API_KEY}). Compared in constant time.
 * Missing/wrong key → {@code 401}. This endpoint bypasses OAuth by design (for curl-ability).
 *
 * <p><b>Production guard:</b> if a production Spring profile is active AND the key is still the
 * default, every request is refused with {@code 503} — the default secret must never guard an
 * always-on endpoint in production.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminOpsController {

  private static final Logger log = LoggerFactory.getLogger(AdminOpsController.class);

  private static final String DEFAULT_KEY = "local-curation-key";

  private final LocalizeExternalImagesUseCase localizeExternalImagesUseCase;
  private final SetSpeakerPhotoFromUrlUseCase setSpeakerPhotoFromUrlUseCase;
  private final ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase;
  private final SetSpeakerLinksUseCase setSpeakerLinksUseCase;
  private final Environment environment;

  @Value("${curation.api-key:local-curation-key}")
  private String apiKey;

  public AdminOpsController(
      LocalizeExternalImagesUseCase localizeExternalImagesUseCase,
      SetSpeakerPhotoFromUrlUseCase setSpeakerPhotoFromUrlUseCase,
      ManageSpeakerCompanyUseCase manageSpeakerCompanyUseCase,
      SetSpeakerLinksUseCase setSpeakerLinksUseCase,
      Environment environment) {
    this.localizeExternalImagesUseCase = localizeExternalImagesUseCase;
    this.setSpeakerPhotoFromUrlUseCase = setSpeakerPhotoFromUrlUseCase;
    this.manageSpeakerCompanyUseCase = manageSpeakerCompanyUseCase;
    this.setSpeakerLinksUseCase = setSpeakerLinksUseCase;
    this.environment = environment;
  }

  /** Guard outcome: either the request may proceed, or a ResponseEntity to return immediately. */
  private Optional<ResponseEntity<?>> authorize(String key) {
    if (isProduction() && DEFAULT_KEY.equals(apiKey)) {
      log.error("Refusing /api/admin request: ops key is still the default in a production profile."
          + " Set CURATION_API_KEY to a real secret.");
      return Optional.of(
          ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
              .body(Map.of("error", "ops key not configured: default key refused in production;"
                  + " set CURATION_API_KEY")));
    }
    if (key == null || !constantTimeEquals(apiKey, key)) {
      return Optional.of(
          ResponseEntity.status(HttpStatus.UNAUTHORIZED)
              .body(Map.of("error", "Invalid or missing X-Ops-Key")));
    }
    return Optional.empty();
  }

  private boolean isProduction() {
    for (String profile : environment.getActiveProfiles()) {
      if (profile.equalsIgnoreCase("prod") || profile.equalsIgnoreCase("production")) {
        return true;
      }
    }
    return false;
  }

  private static boolean constantTimeEquals(String a, String b) {
    return MessageDigest.isEqual(
        a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
  }

  /** Optional JSON body for localize-images; all fields fall back to the query-param defaults. */
  record LocalizeBody(Scope scope, Boolean dryRun, Boolean includeLinkedin, Integer limit) {}

  @PostMapping("/localize-images")
  public ResponseEntity<?> localizeImages(
      @RequestHeader(value = "X-Ops-Key", required = false) String key,
      @RequestParam(value = "scope", required = false) Scope scopeParam,
      @RequestParam(value = "dryRun", required = false) Boolean dryRunParam,
      @RequestParam(value = "includeLinkedin", required = false) Boolean includeLinkedinParam,
      @RequestParam(value = "limit", required = false) Integer limitParam,
      @RequestBody(required = false) LocalizeBody body) {
    Optional<ResponseEntity<?>> denied = authorize(key);
    if (denied.isPresent()) {
      return denied.get();
    }

    Scope scope = firstNonNull(scopeParam, body == null ? null : body.scope(), Scope.BOTH);
    boolean dryRun = firstNonNull(dryRunParam, body == null ? null : body.dryRun(), Boolean.FALSE);
    boolean includeLinkedin =
        firstNonNull(includeLinkedinParam, body == null ? null : body.includeLinkedin(), Boolean.FALSE);
    Integer limit = firstNonNull(limitParam, body == null ? null : body.limit(), null);

    Result result =
        localizeExternalImagesUseCase.execute(new Input(scope, dryRun, includeLinkedin, limit));
    return ResponseEntity.ok(toSummary(result, dryRun));
  }

  private static Map<String, Object> toSummary(Result result, boolean dryRun) {
    Map<String, Object> counts =
        Map.of(
            "localized", result.count(Outcome.LOCALIZED),
            "would", result.count(Outcome.WOULD_LOCALIZE),
            "linkedinSkipped", result.count(Outcome.SKIPPED_LINKEDIN),
            "failed", result.count(Outcome.FAILED),
            "alreadyLocal", result.count(Outcome.SKIPPED_ALREADY_LOCAL),
            "noUrl", result.count(Outcome.SKIPPED_NO_URL));
    List<Map<String, Object>> itemViews =
        result.items().stream().map(AdminOpsController::toItemView).toList();
    return Map.of("dryRun", dryRun, "counts", counts, "items", itemViews);
  }

  private static Map<String, Object> toItemView(Item i) {
    java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
    m.put("kind", i.kind());
    m.put("entityId", i.entityId());
    m.put("name", i.name());
    m.put("status", i.outcome().name());
    m.put("sourceUrl", i.sourceUrl());
    m.put("detail", i.detail());
    return m;
  }

  /** Body for setting a speaker photo from an external image URL. */
  record PhotoBody(String url) {}

  @PostMapping("/speakers/{speakerId}/photo")
  public ResponseEntity<?> setSpeakerPhoto(
      @PathVariable Long speakerId,
      @RequestHeader(value = "X-Ops-Key", required = false) String key,
      @RequestBody PhotoBody body) {
    Optional<ResponseEntity<?>> denied = authorize(key);
    if (denied.isPresent()) {
      return denied.get();
    }
    String url = body == null ? null : body.url();
    SetSpeakerPhotoFromUrlUseCase.Result result =
        setSpeakerPhotoFromUrlUseCase.execute(
            new SetSpeakerPhotoFromUrlUseCase.Input(speakerId, url));
    if (!result.success()) {
      return ResponseEntity.badRequest().body(Map.of("error", result.errorMessage()));
    }
    Map<String, Object> ok = new java.util.LinkedHashMap<>();
    ok.put("imageUuid", result.imageUuid().toString());
    ok.put("speakerId", speakerId);
    ok.put("width", result.width());
    ok.put("height", result.height());
    return ResponseEntity.ok(ok);
  }

  /** Body for adding a speaker's employment at a company. Dates are ISO {@code yyyy-MM-dd}. */
  record SpeakerCompanyBody(Long companyId, String jobTitle, LocalDate startDate, LocalDate endDate) {}

  /**
   * Add an employment relationship: the speaker worked at {@code companyId} as {@code jobTitle} from
   * {@code startDate} to {@code endDate} (null end = current). Goes through the event-sourced
   * {@link ManageSpeakerCompanyUseCase} (publishes {@code SPEAKER_ASSIGNED_TO_COMPANY}); the use case
   * validates that both exist and rejects an overlapping relationship with the same company.
   */
  @PostMapping("/speakers/{speakerId}/companies")
  public ResponseEntity<?> addSpeakerCompany(
      @PathVariable Long speakerId,
      @RequestHeader(value = "X-Ops-Key", required = false) String key,
      @RequestBody SpeakerCompanyBody body) {
    Optional<ResponseEntity<?>> denied = authorize(key);
    if (denied.isPresent()) {
      return denied.get();
    }
    if (body == null || body.companyId() == null) {
      return ResponseEntity.badRequest().body(Map.of("error", "companyId is required"));
    }
    ManageSpeakerCompanyUseCase.Result result =
        manageSpeakerCompanyUseCase.execute(
            ManageSpeakerCompanyUseCase.Input.add(
                speakerId, body.companyId(), body.jobTitle(), body.startDate(), body.endDate()));
    if (!result.success()) {
      return ResponseEntity.badRequest().body(Map.of("error", result.errorMessage()));
    }
    var rel = result.speakerCompany();
    Map<String, Object> ok = new java.util.LinkedHashMap<>();
    ok.put("id", rel == null ? null : rel.id());
    ok.put("speakerId", speakerId);
    ok.put("companyId", body.companyId());
    ok.put("jobTitle", body.jobTitle());
    ok.put("startDate", body.startDate());
    ok.put("endDate", body.endDate());
    ok.put("current", rel == null ? null : rel.current());
    return ResponseEntity.ok(ok);
  }

  /** Body for setting a speaker's social links. Any null field is left unchanged. */
  record SpeakerLinksBody(String linkedinUrl, String twitterHandle, String githubHandle,
                          String websiteUrl) {}

  /** Set a speaker's social links (partial/additive — a null field keeps the current value). */
  @PostMapping("/speakers/{speakerId}/links")
  public ResponseEntity<?> setSpeakerLinks(
      @PathVariable Long speakerId,
      @RequestHeader(value = "X-Ops-Key", required = false) String key,
      @RequestBody SpeakerLinksBody body) {
    Optional<ResponseEntity<?>> denied = authorize(key);
    if (denied.isPresent()) {
      return denied.get();
    }
    if (body == null) {
      return ResponseEntity.badRequest().body(Map.of("error", "request body is required"));
    }
    SetSpeakerLinksUseCase.Result result =
        setSpeakerLinksUseCase.execute(
            new SetSpeakerLinksUseCase.Input(
                speakerId, body.linkedinUrl(), body.twitterHandle(), body.githubHandle(),
                body.websiteUrl()));
    if (!result.success()) {
      return ResponseEntity.badRequest().body(Map.of("error", result.errorMessage()));
    }
    Map<String, Object> ok = new java.util.LinkedHashMap<>();
    ok.put("speakerId", speakerId);
    ok.put("linkedinUrl", body.linkedinUrl());
    ok.put("twitterHandle", body.twitterHandle());
    ok.put("githubHandle", body.githubHandle());
    ok.put("websiteUrl", body.websiteUrl());
    return ResponseEntity.ok(ok);
  }

  @SafeVarargs
  private static <T> T firstNonNull(T... values) {
    for (T v : values) {
      if (v != null) {
        return v;
      }
    }
    return null;
  }
}
