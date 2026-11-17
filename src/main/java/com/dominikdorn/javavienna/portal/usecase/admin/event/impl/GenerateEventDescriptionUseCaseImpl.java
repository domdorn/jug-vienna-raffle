package com.dominikdorn.javavienna.portal.usecase.admin.event.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.in.DescriptionGeneratorService;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.usecase.admin.event.GenerateEventDescriptionUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.event.GetEventDraftByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DisplayTalkListUseCase;

@Service
@Transactional(readOnly = true)
public class GenerateEventDescriptionUseCaseImpl implements GenerateEventDescriptionUseCase {

  private final GetEventDraftByIdUseCase getEventDraftByIdUseCase;
  private final DisplayTalkListUseCase displayTalkListUseCase;
  private final SpeakerPort speakerPort;
  private final DescriptionGeneratorService descriptionGeneratorService;

  public GenerateEventDescriptionUseCaseImpl(
      GetEventDraftByIdUseCase getEventDraftByIdUseCase,
      DisplayTalkListUseCase displayTalkListUseCase,
      SpeakerPort speakerPort,
      DescriptionGeneratorService descriptionGeneratorService) {
    this.getEventDraftByIdUseCase = getEventDraftByIdUseCase;
    this.displayTalkListUseCase = displayTalkListUseCase;
    this.speakerPort = speakerPort;
    this.descriptionGeneratorService = descriptionGeneratorService;
  }

  @Override
  public Result execute(Input input) {
    if (input.eventId() == null) {
      return Result.failure("Event ID is required");
    }

    // Get event draft
    Optional<EventDraftRecord> eventOpt = getEventDraftByIdUseCase.execute(input.eventId());
    if (eventOpt.isEmpty()) {
      return Result.failure("Event not found with ID: " + input.eventId());
    }

    EventDraftRecord event = eventOpt.get();

    // Get talks for the event
    DisplayTalkListUseCase.Input talkInput = new DisplayTalkListUseCase.Input(input.eventId());
    var talkResult = displayTalkListUseCase.execute(talkInput);

    // Convert talk items to TalkRecords
    List<TalkRecord> talks =
        talkResult.talks().stream()
            .map(
                talkItem ->
                    new TalkRecord(
                        talkItem.id(),
                        talkItem.title(),
                        talkItem.description(),
                        60, // Default duration
                        talkItem.orderPosition(),
                        talkItem.speakers().stream()
                            .map(SpeakerRecord::id)
                            .collect(Collectors.toList()),
                        "en", // Default language
                        "en", // Default language
                        talkItem.createdAt(),
                        talkItem.updatedAt(),
                        List.of() // Empty resources
                        ))
            .collect(Collectors.toList());

    // Get speakers for talks
    Map<Long, SpeakerRecord> speakerMap = new HashMap<>();
    for (TalkRecord talk : talks) {
      for (Long speakerId : talk.speakerIds()) {
        if (!speakerMap.containsKey(speakerId)) {
          speakerPort.findById(speakerId).ifPresent(speaker -> speakerMap.put(speakerId, speaker));
        }
      }
    }

    // Generate description
    String generatedDescription =
        descriptionGeneratorService.generateDescription(event, talks, speakerMap);

    return Result.success(generatedDescription);
  }
}
