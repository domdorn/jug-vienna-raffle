package com.dominikdorn.javavienna.portal.usecase.admin.speaker.impl;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.DisplaySpeakerListAdminUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.dto.SpeakerListAdminViewData;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.dto.SpeakerListAdminViewData.SpeakerAdminItem;

@Service
@Transactional(readOnly = true)
public class DisplaySpeakerListAdminUseCaseImpl implements DisplaySpeakerListAdminUseCase {

  private final SpeakerWritePort speakerWritePort;
  private final CompanyWritePort companyWritePort;
  private final SpeakerBadgePort speakerBadgePort;
  private final TalkWritePort talkWritePort;

  public DisplaySpeakerListAdminUseCaseImpl(
      SpeakerWritePort speakerWritePort,
      CompanyWritePort companyWritePort,
      SpeakerBadgePort speakerBadgePort,
      TalkWritePort talkWritePort) {
    this.speakerWritePort = speakerWritePort;
    this.companyWritePort = companyWritePort;
    this.speakerBadgePort = speakerBadgePort;
    this.talkWritePort = talkWritePort;
  }

  @Override
  public SpeakerListAdminViewData execute(Input input) {
    // Get speakers based on filters
    List<SpeakerRecord> speakers;

    if (input.searchTerm() != null && !input.searchTerm().isBlank()) {
      speakers =
          Boolean.TRUE.equals(input.activeOnly())
              ? new ArrayList<>(speakerWritePort.searchActive(input.searchTerm()))
              :
              // For non-active search, we need to get all and filter manually
              speakerWritePort.findAll().stream()
                  .filter(
                      speaker ->
                          speaker.name().toLowerCase().contains(input.searchTerm().toLowerCase())
                              || (speaker.bio() != null
                                  && speaker
                                      .bio()
                                      .toLowerCase()
                                      .contains(input.searchTerm().toLowerCase())))
                  .collect(Collectors.toList());
    } else if (Boolean.TRUE.equals(input.activeOnly())) {
      speakers = new ArrayList<>(speakerWritePort.findAllActive());
    } else {
      speakers = new ArrayList<>(speakerWritePort.findAll());
    }

    // Sort by name
    speakers.sort(Comparator.comparing(SpeakerRecord::name));

    // Collect all speaker IDs for batch loading
    List<Long> speakerIds =
        speakers.stream().map(SpeakerRecord::id).filter(Objects::nonNull).toList();

    // Batch load related data
    Map<Long, List<SpeakerCompanyRecord>> companiesBySpeaker = new HashMap<>();
    Map<Long, List<SpeakerBadgeRecord>> badgesBySpeaker = new HashMap<>();
    Map<Long, Integer> talkCountBySpeaker = new HashMap<>();

    for (Long speakerId : speakerIds) {
      companiesBySpeaker.put(
          speakerId, companyWritePort.findSpeakerCompaniesBySpeakerId(speakerId));
      badgesBySpeaker.put(speakerId, speakerBadgePort.findBySpeakerId(speakerId));
      talkCountBySpeaker.put(speakerId, talkWritePort.findBySpeakerId(speakerId).size());
    }

    // Transform to view data
    List<SpeakerAdminItem> speakerItems =
        speakers.stream()
            .map(
                speaker ->
                    new SpeakerAdminItem(
                        speaker.id(),
                        speaker.name(),
                        speaker.bio(),
                        speaker.profilePicUrl(),
                        speaker.profileImageUuid(),
                        speaker.linkedinUrl(),
                        speaker.twitterHandle(),
                        speaker.githubHandle(),
                        speaker.websiteUrl(),
                        speaker.active(),
                        companiesBySpeaker.getOrDefault(speaker.id(), List.of()),
                        badgesBySpeaker.getOrDefault(speaker.id(), List.of()),
                        talkCountBySpeaker.getOrDefault(speaker.id(), 0),
                        speaker.createdAt(),
                        speaker.updatedAt()))
            .toList();

    return new SpeakerListAdminViewData(speakerItems, speakerItems.size());
  }
}
