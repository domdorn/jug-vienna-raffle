package com.dominikdorn.javavienna.portal.usecase.event.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.event.GetEventParticipantsWithAvatarsUseCase;

@Service
@Transactional(readOnly = true)
public class GetEventParticipantsWithAvatarsUseCaseImpl
    implements GetEventParticipantsWithAvatarsUseCase {

  private static final Logger logger =
      LoggerFactory.getLogger(GetEventParticipantsWithAvatarsUseCaseImpl.class);

  private final MeetupPort meetupPort;

  public GetEventParticipantsWithAvatarsUseCaseImpl(MeetupPort meetupPort) {
    this.meetupPort = meetupPort;
  }

  @Override
  public Result execute(Input input) {
    try {
      // Validate event exists
      EventRecord event =
          meetupPort
              .getEventById(input.eventId())
              .orElseThrow(
                  () -> new IllegalArgumentException("Event not found: " + input.eventId()));

      // Get all participants for the event
      List<ParticipantRecord> participants = meetupPort.getParticipantsForEvent(event);

      // Filter to only those who RSVP'd yes
      List<ParticipantRecord> confirmedParticipants =
          participants.stream()
              .filter(p -> p.rsvpStatus() == ParticipantRecord.RsvpStatus.YES)
              .toList();

      // Convert to avatar DTOs
      List<ParticipantAvatar> avatars =
          confirmedParticipants.stream()
              .filter(
                  p ->
                      !input.onlyWithPhotos()
                          || (p.member() != null && p.member().photoUrl() != null))
              .filter(p -> p.member() != null)
              .map(
                  p ->
                      new ParticipantAvatar(
                          p.member().id(),
                          p.member().name(),
                          p.member().photoUrl(),
                          p.isOrganizer(),
                          p.attendanceStatus() == ParticipantRecord.AttendanceStatus.ATTENDED))
              .collect(Collectors.toList());

      // Count participants with photos
      int withPhotosCount =
          (int)
              avatars.stream().filter(a -> a.photoUrl() != null && !a.photoUrl().isEmpty()).count();

      logger.info(
          "Retrieved {} participants for event {}, {} with photos",
          avatars.size(),
          input.eventId(),
          withPhotosCount);

      return Result.success(avatars, confirmedParticipants.size(), withPhotosCount);

    } catch (Exception e) {
      logger.error("Error retrieving participants for event {}", input.eventId(), e);
      return Result.failure("Failed to retrieve participants: " + e.getMessage());
    }
  }
}
