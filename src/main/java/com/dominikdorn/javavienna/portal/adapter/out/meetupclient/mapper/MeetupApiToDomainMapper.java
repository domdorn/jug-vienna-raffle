package com.dominikdorn.javavienna.portal.adapter.out.meetupclient.mapper;

import java.util.stream.Collectors;

import com.dominikdorn.javavienna.portal.adapter.out.meetupclient.MeetupAPIClient;
import com.dominikdorn.javavienna.portal.adapter.out.meetupclient.MeetupAPIClient.MeetupEventWithRSVPs;
import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventRecordWithRSVPs;
import com.dominikdorn.javavienna.portal.domain.model.EventRecordWithRSVPs.RSVPMember;

/** Mapper for converting Meetup API objects to domain models */
public class MeetupApiToDomainMapper {

  private MeetupApiToDomainMapper() {
    // Utility class
  }

  public static EventRecord toEventRecord(MeetupAPIClient.MeetupEvent apiEvent) {
    return new EventRecord(
        null, // No local ID from API
        apiEvent.id(),
        apiEvent.title(),
        apiEvent.description(),
        apiEvent.dateTime(),
        null, // venue not available in API
        apiEvent.eventUrl());
  }

  public static EventRecordWithRSVPs toEventRecordWithRSVPs(MeetupEventWithRSVPs v) {
    var members =
        v.rsvps().stream()
            .map(
                rsvp ->
                    new RSVPMember(
                        rsvp.id(),
                        rsvp.name(),
                        rsvp.email(),
                        rsvp.memberPhoto() != null
                            ? rsvp.memberPhoto().highResUrl()
                            : null, // Use high-res photo if available
                        rsvp.id(), // RSVP ID
                        Boolean.FALSE, // isOrganizer not available in API
                        Boolean.FALSE // hasEnteredRaffle not available in API
                        ))
            .collect(Collectors.toList());

    return new EventRecordWithRSVPs(
        null, // No local ID from API
        v.id(),
        v.title(),
        v.description(),
        v.dateTime(),
        null, // venue not available in API
        null, // eventUrl not available in API
        members);
  }
}
