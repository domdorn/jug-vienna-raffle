package com.dominikdorn.javavienna.portal.adapter.in.shell;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.CommandGroup;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Input;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Item;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Outcome;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Result;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase.Scope;

/**
 * Shell commands to re-host third-party images (speaker photos, company/sponsor logos) in the app's
 * own image store, so the public site stops hot-linking them and leaking visitor IPs. See
 * {@link LocalizeExternalImagesUseCase}.
 */
@Component
@CommandGroup(name = "Data Curation")
public class ImageShellCommands {

  private final LocalizeExternalImagesUseCase localizeExternalImagesUseCase;

  public ImageShellCommands(LocalizeExternalImagesUseCase localizeExternalImagesUseCase) {
    this.localizeExternalImagesUseCase = localizeExternalImagesUseCase;
  }

  @Command(
      name = "localize-images",
      description =
          "Download external speaker photos / company logos into the local image store and link"
              + " them (idempotent; LinkedIn skipped unless --include-linkedin)")
  public String localizeImages(
      @Option(
              longName = "scope",
              description = "SPEAKERS | COMPANIES | BOTH (default BOTH)",
              defaultValue = "BOTH")
          Scope scope,
      @Option(longName = "dry-run", description = "Report what would happen; write nothing")
          boolean dryRun,
      @Option(
              longName = "include-linkedin",
              description = "Also fetch media.licdn.com photos (PII, expiring URLs; off by default)")
          boolean includeLinkedIn,
      @Option(longName = "limit", description = "Max images to actually fetch this run")
          Integer limit) {
    Result result =
        localizeExternalImagesUseCase.execute(new Input(scope, dryRun, includeLinkedIn, limit));
    return format(result, dryRun);
  }

  private static String format(Result result, boolean dryRun) {
    StringBuilder sb = new StringBuilder();
    sb.append(dryRun ? "DRY RUN — nothing written.\n" : "");
    for (Item i : result.items()) {
      if (i.outcome() == Outcome.SKIPPED_ALREADY_LOCAL || i.outcome() == Outcome.SKIPPED_NO_URL) {
        continue; // keep the report focused on candidates that needed a decision
      }
      sb.append(
          String.format(
              "%-9s #%-5d %-25s %-22s %s%n",
              i.kind(),
              i.entityId(),
              truncate(i.name(), 25),
              i.outcome(),
              i.detail() != null ? i.detail() : (i.sourceUrl() != null ? i.sourceUrl() : "")));
    }
    sb.append("---\n");
    sb.append(
        String.format(
            "localized=%d would=%d linkedin-skipped=%d failed=%d already-local=%d no-url=%d%n",
            result.count(Outcome.LOCALIZED),
            result.count(Outcome.WOULD_LOCALIZE),
            result.count(Outcome.SKIPPED_LINKEDIN),
            result.count(Outcome.FAILED),
            result.count(Outcome.SKIPPED_ALREADY_LOCAL),
            result.count(Outcome.SKIPPED_NO_URL)));
    if (result.count(Outcome.SKIPPED_LINKEDIN) > 0) {
      sb.append("Note: LinkedIn photos were skipped (PII / expiring). Re-run with --include-linkedin to fetch them.\n");
    }
    return sb.toString();
  }

  private static String truncate(String s, int max) {
    if (s == null) {
      return "";
    }
    return s.length() <= max ? s : s.substring(0, max - 1) + "…";
  }
}
