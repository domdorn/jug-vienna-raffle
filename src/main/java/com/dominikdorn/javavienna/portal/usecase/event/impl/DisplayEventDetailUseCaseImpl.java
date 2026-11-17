package com.dominikdorn.javavienna.portal.usecase.event.impl;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.*;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;
import com.dominikdorn.javavienna.portal.port.out.TalkSpeakerBioPort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.event.DisplayEventDetailUseCase;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventDetailViewData;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventDetailViewData.*;

@Service
@Transactional(readOnly = true)
public class DisplayEventDetailUseCaseImpl implements DisplayEventDetailUseCase {

  private static final ZoneId VIENNA_ZONE = ZoneId.of("Europe/Vienna");

  private final EventDraftPort eventDraftPort;
  private final TalkWritePort talkWritePort;
  private final SpeakerWritePort speakerWritePort;
  private final CompanyWritePort companyWritePort;
  private final SponsorshipPort sponsorshipPort;
  private final TalkSpeakerBioPort talkSpeakerBioPort;

  public DisplayEventDetailUseCaseImpl(
      EventDraftPort eventDraftPort,
      TalkWritePort talkWritePort,
      SpeakerWritePort speakerWritePort,
      CompanyWritePort companyWritePort,
      SponsorshipPort sponsorshipPort,
      TalkSpeakerBioPort talkSpeakerBioPort) {
    this.eventDraftPort = eventDraftPort;
    this.talkWritePort = talkWritePort;
    this.speakerWritePort = speakerWritePort;
    this.companyWritePort = companyWritePort;
    this.sponsorshipPort = sponsorshipPort;
    this.talkSpeakerBioPort = talkSpeakerBioPort;
  }

  @Override
  public EventDetailViewData execute(Long eventId) {
    // Get event
    EventDraftRecord event =
        eventDraftPort
            .getEventDraftById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

    // Get talks for this event
    List<TalkRecord> talks = talkWritePort.findByEventId(eventId);

    // Collect all speaker IDs
    Set<Long> speakerIds = new HashSet<>();
    for (TalkRecord talk : talks) {
      if (talk.speakerIds() != null) {
        speakerIds.addAll(talk.speakerIds());
      }
    }

    // Fetch all speakers
    Map<Long, SpeakerRecord> speakersById = new HashMap<>();
    if (!speakerIds.isEmpty()) {
      List<SpeakerRecord> speakers = speakerWritePort.findByIds(new ArrayList<>(speakerIds));
      for (SpeakerRecord speaker : speakers) {
        speakersById.put(speaker.id(), speaker);
      }
    }

    // Convert to Vienna time
    ZonedDateTime viennaStartTime = null;
    ZonedDateTime viennaEndTime = null;
    if (event.startDateTime() != null) {
      viennaStartTime = event.startDateTime().atZoneSameInstant(VIENNA_ZONE);

      // Calculate end time if duration is available
      if (event.duration() != null && !event.duration().isEmpty()) {
        try {
          Duration duration = Duration.parse(event.duration());
          viennaEndTime = viennaStartTime.plus(duration);
        } catch (Exception e) {
          // Ignore parsing errors
        }
      }
    }

    // Transform talks to view data
    List<TalkDetail> talkDetails =
        talks.stream()
            .map(
                talk -> {
                  List<SpeakerInfo> speakerInfos = new ArrayList<>();

                  // Per-talk bio overrides: use the bio as it was for this talk when set,
                  // otherwise fall back to the speaker's current default bio.
                  Map<Long, String> talkBios = talkSpeakerBioPort.getBios(talk.id());

                  if (talk.speakerIds() != null) {
                    for (Long speakerId : talk.speakerIds()) {
                      SpeakerRecord speaker = speakersById.get(speakerId);
                      if (speaker != null) {
                        // Get company info at event date
                        String companyName = null;
                        String jobTitle = null;

                        if (event.startDateTime() != null) {
                          Optional<SpeakerCompanyRecord> companyAtDate =
                              companyWritePort.findCompanyBySpeakerIdAndDate(
                                  speaker.id(), event.startDateTime().toLocalDate());

                          if (companyAtDate.isPresent()) {
                            Optional<CompanyRecord> company =
                                companyWritePort.findById(companyAtDate.get().companyId());
                            if (company.isPresent()) {
                              companyName = company.get().name();
                              jobTitle = companyAtDate.get().jobTitle();
                            }
                          }
                        }

                        speakerInfos.add(
                            new SpeakerInfo(
                                speaker.id(),
                                speaker.name(),
                                talkBios.getOrDefault(speaker.id(), speaker.bio()),
                                speaker.profilePicUrl(),
                                speaker.profileImageUuid(),
                                companyName,
                                jobTitle,
                                speaker.linkedinUrl(),
                                speaker.twitterHandle(),
                                speaker.githubHandle(),
                                speaker.websiteUrl()));
                      }
                    }
                  }

                  // Transform resources
                  List<ResourceInfo> resources = new ArrayList<>();
                  if (talk.resources() != null) {
                    for (TalkResourceRecord resource : talk.resources()) {
                      String displayTitle =
                          resource.title() != null && !resource.title().isEmpty()
                              ? resource.title()
                              : switch (resource.resourceType()) {
                                case SLIDES -> "Slides";
                                case CODE -> "Source Code";
                                case VIDEO -> "Video";
                              };

                      resources.add(
                          new ResourceInfo(
                              resource.resourceType().name(),
                              resource.url(),
                              resource.title(),
                              displayTitle));
                    }
                  }

                  return new TalkDetail(
                      talk.id(),
                      talk.title(),
                      talk.description(),
                      talk.durationMinutes(),
                      speakerInfos,
                      resources);
                })
            .toList();

    // Get sponsors active at the time of the event
    List<SponsorInfo> sponsors = new ArrayList<>();
    if (event.startDateTime() != null) {
      List<SponsorshipRecord> activeSponsors =
          sponsorshipPort.findActiveOnDate(event.startDateTime().toLocalDate());

      // Get company details for each sponsor
      for (SponsorshipRecord sponsorship : activeSponsors) {
        Optional<CompanyRecord> company = companyWritePort.findById(sponsorship.companyId());
        if (company.isPresent()) {
          CompanyRecord c = company.get();
          sponsors.add(
              new SponsorInfo(
                  c.id(),
                  c.name(),
                  c.logoUrl(),
                  c.logoImageUuid(),
                  c.websiteUrl(),
                  sponsorship.sponsorshipLevel()));
        }
      }
    }

    return new EventDetailViewData(
        event.id(),
        event.title(),
        event.description(),
        event.startDateTime(),
        viennaStartTime,
        viennaEndTime,
        event.duration(),
        event.venueId(),
        event.meetupEventUrl(),
        talkDetails,
        Boolean.TRUE.equals(event.prizesEnabled()),
        sponsors);
  }
}
