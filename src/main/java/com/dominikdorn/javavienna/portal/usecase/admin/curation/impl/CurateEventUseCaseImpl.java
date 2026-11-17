package com.dominikdorn.javavienna.portal.usecase.admin.curation.impl;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkSpeakerBioPort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.curation.CurateEventUseCase;

@Service
@Transactional
public class CurateEventUseCaseImpl implements CurateEventUseCase {

  private static final Logger logger = LoggerFactory.getLogger(CurateEventUseCaseImpl.class);

  private final EventDraftPort eventDraftPort;
  private final TalkWritePort talkWritePort;
  private final SpeakerWritePort speakerWritePort;
  private final TalkSpeakerBioPort talkSpeakerBioPort;
  private final Clock clock;

  public CurateEventUseCaseImpl(
      EventDraftPort eventDraftPort,
      TalkWritePort talkWritePort,
      SpeakerWritePort speakerWritePort,
      TalkSpeakerBioPort talkSpeakerBioPort,
      Clock clock) {
    this.eventDraftPort = eventDraftPort;
    this.talkWritePort = talkWritePort;
    this.speakerWritePort = speakerWritePort;
    this.talkSpeakerBioPort = talkSpeakerBioPort;
    this.clock = clock;
  }

  @Override
  public Result execute(Request input) {
    try {
      if (input.eventId() == null) {
        return Result.failure("eventId is required");
      }
      Optional<EventDraftRecord> event = eventDraftPort.getEventDraftById(input.eventId());
      if (event.isEmpty()) {
        return Result.failure("Event not found with ID: " + input.eventId());
      }
      List<String> log = new ArrayList<>();

      if (input.description() != null) {
        eventDraftPort.saveEventDraft(event.get().withDescription(input.description()));
        log.add("updated event description");
      }

      // Index existing talks by normalized title to update-in-place (idempotent).
      Map<String, TalkRecord> existingByTitle = new HashMap<>();
      for (TalkRecord t : talkWritePort.findByEventId(input.eventId())) {
        existingByTitle.putIfAbsent(norm(t.title()), t);
      }

      int position = 0;
      for (TalkSpec spec : nullSafe(input.talks())) {
        position++;
        int order = spec.order() != null ? spec.order() : position;

        List<Long> speakerIds = new ArrayList<>();
        for (SpeakerSpec s : nullSafe(spec.speakers())) {
          speakerIds.add(resolveSpeaker(s, log));
        }

        List<TalkResourceRecord> resources = buildResources(spec);

        TalkRecord existing = existingByTitle.get(norm(spec.title()));
        TalkRecord saved;
        if (existing != null) {
          TalkRecord updated =
              new TalkRecord(
                  existing.id(),
                  spec.title().trim(),
                  spec.description(),
                  existing.durationMinutes(),
                  order,
                  speakerIds,
                  existing.talkLanguage(),
                  existing.slidesLanguage(),
                  existing.createdAt(),
                  LocalDateTime.now(clock),
                  resources);
          saved = talkWritePort.update(updated, input.eventId());
          log.add("updated talk #" + saved.id() + " '" + saved.title() + "'");
        } else {
          TalkRecord created =
              new TalkRecord(
                  null,
                  spec.title().trim(),
                  spec.description(),
                  60,
                  order,
                  speakerIds,
                  "en",
                  "en",
                  LocalDateTime.now(clock),
                  LocalDateTime.now(clock),
                  resources);
          saved = talkWritePort.save(created, input.eventId());
          log.add("created talk #" + saved.id() + " '" + saved.title() + "'");
        }

        // Per-talk bios: one per speaker spec (aligned by position with speakerIds).
        List<SpeakerSpec> specs = nullSafe(spec.speakers());
        for (int i = 0; i < specs.size(); i++) {
          Long speakerId = speakerIds.get(i);
          String bio = specs.get(i).bio();
          if (bio != null && !bio.isBlank()) {
            talkSpeakerBioPort.setBio(saved.id(), speakerId, bio.trim());
          } else {
            talkSpeakerBioPort.clearBio(saved.id(), speakerId);
          }
        }
      }

      logger.info("Curated event {} ({} talks)", input.eventId(), nullSafe(input.talks()).size());
      return Result.ok(log);

    } catch (Exception e) {
      logger.error("Error curating event {}", input.eventId(), e);
      return Result.failure("Failed to curate event: " + e.getMessage());
    }
  }

  private Long resolveSpeaker(SpeakerSpec s, List<String> log) {
    String name = s.name().trim();
    Optional<SpeakerRecord> existing = speakerWritePort.findByName(name);
    if (existing.isPresent()) {
      SpeakerRecord e = existing.get();
      SpeakerRecord enriched = fillMissingSocials(e, s);
      if (enriched != e) {
        speakerWritePort.update(enriched);
        log.add("enriched speaker #" + e.id() + " (" + name + ") socials");
      }
      return e.id();
    }
    SpeakerRecord created =
        speakerWritePort.save(
            new SpeakerRecord(
                null,
                name,
                blankToNull(s.bio()),
                null,
                null,
                blankToNull(s.linkedinUrl()),
                blankToNull(s.twitterHandle()),
                blankToNull(s.githubHandle()),
                blankToNull(s.websiteUrl()),
                true,
                LocalDateTime.now(clock),
                LocalDateTime.now(clock)));
    log.add("created speaker #" + created.id() + " '" + name + "'");
    return created.id();
  }

  /**
   * Return a copy of the speaker with any currently-empty social field filled from the spec.
   * Never overwrites a value the speaker already has. Returns the same instance if nothing changed.
   */
  private SpeakerRecord fillMissingSocials(SpeakerRecord e, SpeakerSpec s) {
    String linkedin = blankToNull(e.linkedinUrl()) != null ? e.linkedinUrl() : blankToNull(s.linkedinUrl());
    String twitter = blankToNull(e.twitterHandle()) != null ? e.twitterHandle() : blankToNull(s.twitterHandle());
    String github = blankToNull(e.githubHandle()) != null ? e.githubHandle() : blankToNull(s.githubHandle());
    String website = blankToNull(e.websiteUrl()) != null ? e.websiteUrl() : blankToNull(s.websiteUrl());
    boolean changed =
        !java.util.Objects.equals(linkedin, e.linkedinUrl())
            || !java.util.Objects.equals(twitter, e.twitterHandle())
            || !java.util.Objects.equals(github, e.githubHandle())
            || !java.util.Objects.equals(website, e.websiteUrl());
    if (!changed) {
      return e;
    }
    return new SpeakerRecord(
        e.id(),
        e.name(),
        e.bio(),
        e.profilePicUrl(),
        e.profileImageUuid(),
        linkedin,
        twitter,
        github,
        website,
        e.active(),
        e.createdAt(),
        LocalDateTime.now(clock));
  }

  private List<TalkResourceRecord> buildResources(TalkSpec spec) {
    List<TalkResourceRecord> resources = new ArrayList<>();
    int i = 0;
    for (ResourceSpec r : nullSafe(spec.resources())) {
      resources.add(
          TalkResourceRecord.createNew(
              null,
              TalkResourceRecord.ResourceType.valueOf(r.type().trim().toUpperCase()),
              r.url().trim(),
              blankToNull(r.title()),
              i++,
              clock));
    }
    return resources;
  }

  private static String norm(String title) {
    return title == null ? "" : title.trim().toLowerCase();
  }

  private static String blankToNull(String v) {
    return (v == null || v.isBlank()) ? null : v.trim();
  }

  private static <T> List<T> nullSafe(List<T> list) {
    return list == null ? List.of() : list;
  }
}
