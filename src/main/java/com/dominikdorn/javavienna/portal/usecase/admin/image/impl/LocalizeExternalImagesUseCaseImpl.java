package com.dominikdorn.javavienna.portal.usecase.admin.image.impl;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.port.out.ImageFetchPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.company.UpdateCompanyUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerPhotoUseCase;

@Service
public class LocalizeExternalImagesUseCaseImpl implements LocalizeExternalImagesUseCase {

  private static final Logger log = LoggerFactory.getLogger(LocalizeExternalImagesUseCaseImpl.class);

  /** Host whose photos are PII + expiry-token URLs; skipped unless explicitly included. */
  private static final String LINKEDIN_HOST = "media.licdn.com";

  private final SpeakerWritePort speakerWritePort;
  private final CompanyWritePort companyWritePort;
  private final ImageFetchPort imageFetchPort;
  private final ImageServicePort imageService;
  private final SetSpeakerPhotoUseCase setSpeakerPhotoUseCase;
  private final UpdateCompanyUseCase updateCompanyUseCase;

  public LocalizeExternalImagesUseCaseImpl(
      SpeakerWritePort speakerWritePort,
      CompanyWritePort companyWritePort,
      ImageFetchPort imageFetchPort,
      ImageServicePort imageService,
      SetSpeakerPhotoUseCase setSpeakerPhotoUseCase,
      UpdateCompanyUseCase updateCompanyUseCase) {
    this.speakerWritePort = speakerWritePort;
    this.companyWritePort = companyWritePort;
    this.imageFetchPort = imageFetchPort;
    this.imageService = imageService;
    this.setSpeakerPhotoUseCase = setSpeakerPhotoUseCase;
    this.updateCompanyUseCase = updateCompanyUseCase;
  }

  @Override
  public Result execute(Input input) {
    List<Item> items = new ArrayList<>();
    int[] fetched = {0}; // mutable counter for the --limit cap

    if (input.scope() != Scope.COMPANIES) {
      for (SpeakerRecord s : speakerWritePort.findAll()) {
        items.add(processSpeaker(s, input, fetched));
      }
    }
    if (input.scope() != Scope.SPEAKERS) {
      for (CompanyRecord c : companyWritePort.findAll()) {
        items.add(processCompany(c, input, fetched));
      }
    }
    return new Result(items);
  }

  private Item processSpeaker(SpeakerRecord s, Input input, int[] fetched) {
    if (s.profileImageUuid() != null) {
      return item("speaker", s.id(), s.name(), s.profilePicUrl(), Outcome.SKIPPED_ALREADY_LOCAL, null);
    }
    String url = s.profilePicUrl();
    Outcome gate = gate(url, input, fetched);
    if (gate != null) {
      return item("speaker", s.id(), s.name(), url, gate, gateDetail(gate));
    }
    if (input.dryRun()) {
      return item("speaker", s.id(), s.name(), url, Outcome.WOULD_LOCALIZE, null);
    }
    return switch (fetchAndStore(url)) {
      case Stored stored -> {
        fetched[0]++;
        var r = setSpeakerPhotoUseCase.execute(
            new SetSpeakerPhotoUseCase.Input(s.id(), stored.image().uuid()));
        yield r.success()
            ? item("speaker", s.id(), s.name(), url, Outcome.LOCALIZED, stored.image().uuid().toString())
            : item("speaker", s.id(), s.name(), url, Outcome.FAILED, r.errorMessage());
      }
      case StoreFailed f -> item("speaker", s.id(), s.name(), url, Outcome.FAILED, f.reason());
    };
  }

  private Item processCompany(CompanyRecord c, Input input, int[] fetched) {
    if (c.logoImageUuid() != null) {
      return item("company", c.id(), c.name(), c.logoUrl(), Outcome.SKIPPED_ALREADY_LOCAL, null);
    }
    String url = c.logoUrl();
    Outcome gate = gate(url, input, fetched);
    if (gate != null) {
      return item("company", c.id(), c.name(), url, gate, gateDetail(gate));
    }
    if (input.dryRun()) {
      return item("company", c.id(), c.name(), url, Outcome.WOULD_LOCALIZE, null);
    }
    return switch (fetchAndStore(url)) {
      case Stored stored -> {
        fetched[0]++;
        var r = updateCompanyUseCase.execute(
            new UpdateCompanyUseCase.Input(
                c.id(), c.name(), c.description(), c.logoUrl(), stored.image().uuid(),
                c.websiteUrl()));
        yield r.success()
            ? item("company", c.id(), c.name(), url, Outcome.LOCALIZED, stored.image().uuid().toString())
            : item("company", c.id(), c.name(), url, Outcome.FAILED, r.errorMessage());
      }
      case StoreFailed f -> item("company", c.id(), c.name(), url, Outcome.FAILED, f.reason());
    };
  }

  /**
   * Common pre-checks shared by speakers and companies. Returns the outcome to record if the
   * candidate must be skipped, or {@code null} if it is eligible to localize.
   */
  private Outcome gate(String url, Input input, int[] fetched) {
    if (url == null || url.isBlank() || !isExternal(url)) {
      return Outcome.SKIPPED_NO_URL;
    }
    if (isLinkedIn(url) && !input.includeLinkedIn()) {
      return Outcome.SKIPPED_LINKEDIN;
    }
    if (!input.dryRun() && input.limit() != null && fetched[0] >= input.limit()) {
      return Outcome.SKIPPED_NO_URL; // limit reached; treat remaining as not-processed this run
    }
    return null;
  }

  private static String gateDetail(Outcome outcome) {
    return outcome == Outcome.SKIPPED_LINKEDIN
        ? "LinkedIn photo (PII, expiring URL) — use --include-linkedin to fetch"
        : null;
  }

  /** Result of fetch + store: either a stored image, or a failure reason. */
  private sealed interface StoreResult permits Stored, StoreFailed {}

  private record Stored(ImageRecord image) implements StoreResult {}

  private record StoreFailed(String reason) implements StoreResult {}

  private StoreResult fetchAndStore(String url) {
    return switch (imageFetchPort.fetch(url)) {
      case ImageFetchPort.FetchFailed f -> {
        log.warn("Localize: could not fetch {}: {}", url, f.reason());
        yield new StoreFailed(f.reason());
      }
      case ImageFetchPort.Fetched ok -> {
        try {
          String ext = ok.contentType().substring(ok.contentType().indexOf('/') + 1);
          ImageRecord image =
              imageService.uploadImage(
                  new ByteArrayInputStream(ok.bytes()),
                  "localized-" + System.nanoTime() + "." + ext,
                  ok.contentType(),
                  "localize-images");
          yield new Stored(image);
        } catch (Exception e) {
          log.warn("Localize: fetched but could not store {}: {}", url, e.getMessage());
          yield new StoreFailed("store failed: " + e.getMessage());
        }
      }
    };
  }

  private static boolean isExternal(String url) {
    String u = url.toLowerCase(Locale.ROOT);
    return u.startsWith("http://") || u.startsWith("https://");
  }

  private static boolean isLinkedIn(String url) {
    return url.toLowerCase(Locale.ROOT).contains(LINKEDIN_HOST);
  }

  private static Item item(
      String kind, Long id, String name, String url, Outcome outcome, String detail) {
    return new Item(kind, id, name, url, outcome, detail);
  }
}
