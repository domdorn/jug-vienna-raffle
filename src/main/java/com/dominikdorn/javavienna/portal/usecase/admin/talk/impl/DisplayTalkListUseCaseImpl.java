package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DisplayTalkListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.dto.TalkListAdminViewData;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.dto.TalkListAdminViewData.TalkAdminItem;

@Service
@Transactional(readOnly = true)
public class DisplayTalkListUseCaseImpl implements DisplayTalkListUseCase {

  private final TalkWritePort talkWritePort;
  private final EventDraftPort eventDraftPort;
  private final SpeakerWritePort speakerWritePort;

  public DisplayTalkListUseCaseImpl(
      TalkWritePort talkWritePort,
      EventDraftPort eventDraftPort,
      SpeakerWritePort speakerWritePort) {
    this.talkWritePort = talkWritePort;
    this.eventDraftPort = eventDraftPort;
    this.speakerWritePort = speakerWritePort;
  }

  @Override
  public TalkListAdminViewData execute(Input input) {
    // Validate input
    if (input.eventId() == null) {
      return new TalkListAdminViewData(null, "No event specified", List.of(), 0);
    }

    // Get event information
    Optional<EventDraftRecord> eventOpt = eventDraftPort.findById(input.eventId());
    String eventTitle = eventOpt.map(EventDraftRecord::title).orElse("Unknown Event");

    // Get talks for the event - wrap in ArrayList to ensure mutability
    List<TalkRecord> talks = new ArrayList<>(talkWritePort.findByEventId(input.eventId()));

    // Sort by order position
    talks.sort(Comparator.comparing(TalkRecord::orderIndex));

    // Collect all speaker IDs for batch loading
    Set<Long> allSpeakerIds =
        talks.stream().flatMap(talk -> talk.speakerIds().stream()).collect(Collectors.toSet());

    // Batch load all speakers
    Map<Long, SpeakerRecord> speakersById = new HashMap<>();
    if (!allSpeakerIds.isEmpty()) {
      List<SpeakerRecord> speakers = speakerWritePort.findByIds(new ArrayList<>(allSpeakerIds));
      for (SpeakerRecord speaker : speakers) {
        speakersById.put(speaker.id(), speaker);
      }
    }

    // Transform to view data
    List<TalkAdminItem> talkItems =
        talks.stream()
            .map(
                talk -> {
                  // Get speakers for this talk
                  List<SpeakerRecord> talkSpeakers =
                      talk.speakerIds().stream()
                          .map(speakersById::get)
                          .filter(Objects::nonNull)
                          .toList();

                  return new TalkAdminItem(
                      talk.id(),
                      talk.title(),
                      talk.description(),
                      talk.orderIndex(),
                      talkSpeakers,
                      talk.createdAt(),
                      talk.updatedAt());
                })
            .toList();

    return new TalkListAdminViewData(input.eventId(), eventTitle, talkItems, talkItems.size());
  }
}
