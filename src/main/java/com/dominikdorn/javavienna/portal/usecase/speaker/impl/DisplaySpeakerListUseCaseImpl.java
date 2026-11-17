package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.SpeakerListQueryPort;
import com.dominikdorn.javavienna.portal.usecase.speaker.DisplaySpeakerListUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerListViewData;
import com.dominikdorn.javavienna.portal.usecase.speaker.dto.SpeakerListViewData.SpeakerCard;

@Service
@Transactional(readOnly = true)
public class DisplaySpeakerListUseCaseImpl implements DisplaySpeakerListUseCase {

  private final SpeakerListQueryPort speakerListQueryPort;

  public DisplaySpeakerListUseCaseImpl(SpeakerListQueryPort speakerListQueryPort) {
    this.speakerListQueryPort = speakerListQueryPort;
  }

  @Override
  public SpeakerListViewData execute(Input input) {
    List<SpeakerListQueryPort.SpeakerListItem> speakers;

    if (input.searchTerm() != null && !input.searchTerm().isBlank()) {
      speakers = speakerListQueryPort.searchSpeakersForListView(input.searchTerm());
    } else {
      speakers = speakerListQueryPort.findAllActiveSpeakersForListView();
    }

    // Direct mapping - no entity conversion needed!
    List<SpeakerCard> cards =
        speakers.stream()
            .map(
                speaker -> {
                  boolean hasSocialLinks =
                      speaker.hasTwitter() || speaker.hasGithub() || speaker.hasLinkedIn();

                  return new SpeakerCard(
                      speaker.id(),
                      speaker.name(),
                      speaker.profilePicUrl(),
                      speaker.profileImageUuid(),
                      speaker.bio(),
                      speaker.currentCompanyName(),
                      speaker.jobTitle(),
                      null, // twitterHandle - not included in query for privacy
                      null, // githubHandle - not included in query for privacy
                      null, // websiteUrl - not included in query
                      null, // linkedinUrl - not included in query for privacy
                      (speaker.profileImageUuid() != null)
                          || (speaker.profilePicUrl() != null
                              && !speaker.profilePicUrl().isEmpty()),
                      hasSocialLinks,
                      speaker.talkCount());
                })
            .toList();

    return new SpeakerListViewData(cards, cards.size());
  }
}
