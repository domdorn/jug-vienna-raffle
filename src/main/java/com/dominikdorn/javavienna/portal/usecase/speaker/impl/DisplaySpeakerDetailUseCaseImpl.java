package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.SpeakerDetailQueryPort;
import com.dominikdorn.javavienna.portal.usecase.speaker.DisplaySpeakerDetailUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerDetailViewData;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerDetailViewData.*;

@Service
@Transactional(readOnly = true)
public class DisplaySpeakerDetailUseCaseImpl implements DisplaySpeakerDetailUseCase {

  private static final ZoneId VIENNA_ZONE = ZoneId.of("Europe/Vienna");

  private final SpeakerDetailQueryPort speakerDetailQueryPort;

  public DisplaySpeakerDetailUseCaseImpl(SpeakerDetailQueryPort speakerDetailQueryPort) {
    this.speakerDetailQueryPort = speakerDetailQueryPort;
  }

  @Override
  public SpeakerDetailViewData execute(Long speakerId) {
    // Get speaker detail in optimized queries
    SpeakerDetailQueryPort.SpeakerDetail speakerDetail =
        speakerDetailQueryPort
            .findSpeakerDetailById(speakerId)
            .orElseThrow(() -> new IllegalArgumentException("Speaker not found: " + speakerId));

    // Transform talks to view data
    List<TalkHistory> talkHistories =
        speakerDetail.talks().stream()
            .map(
                talk -> {
                  // Convert to Vienna time
                  ZonedDateTime viennaTime = null;
                  if (talk.eventStartDateTime() != null) {
                    viennaTime = talk.eventStartDateTime().atZoneSameInstant(VIENNA_ZONE);
                  }

                  return new TalkHistory(
                      talk.talkId(),
                      talk.title(),
                      talk.durationMinutes(),
                      talk.eventId(),
                      talk.eventTitle(),
                      talk.eventStartDateTime(),
                      viennaTime,
                      talk.companyNameAtEvent(),
                      talk.jobTitleAtEvent());
                })
            .collect(Collectors.toList());

    // Transform career history to view data
    List<CareerHistory> careerHistories =
        speakerDetail.careerHistory().stream()
            .map(
                career ->
                    new CareerHistory(
                        career.companyId(),
                        career.companyName(),
                        career.jobTitle(),
                        career.startDate(),
                        career.endDate(),
                        career.isCurrent(),
                        null // Will be calculated by getPeriodDisplay()
                        ))
            .collect(Collectors.toList());

    // Check if has social links
    boolean hasSocialLinks =
        (speakerDetail.linkedinUrl() != null && !speakerDetail.linkedinUrl().isEmpty())
            || (speakerDetail.twitterHandle() != null && !speakerDetail.twitterHandle().isEmpty())
            || (speakerDetail.githubHandle() != null && !speakerDetail.githubHandle().isEmpty())
            || (speakerDetail.websiteUrl() != null && !speakerDetail.websiteUrl().isEmpty());

    return new SpeakerDetailViewData(
        speakerDetail.id(),
        speakerDetail.name(),
        speakerDetail.bio(),
        speakerDetail.profilePicUrl(),
        speakerDetail.profileImageUuid(),
        speakerDetail.currentCompanyName(),
        speakerDetail.currentJobTitle(),
        speakerDetail.linkedinUrl(),
        speakerDetail.twitterHandle(),
        speakerDetail.githubHandle(),
        speakerDetail.websiteUrl(),
        talkHistories,
        careerHistories,
        (speakerDetail.profileImageUuid() != null)
            || (speakerDetail.profilePicUrl() != null && !speakerDetail.profilePicUrl().isEmpty()),
        hasSocialLinks);
  }
}
