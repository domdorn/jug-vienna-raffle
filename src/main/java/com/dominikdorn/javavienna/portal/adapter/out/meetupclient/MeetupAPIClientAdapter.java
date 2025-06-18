package com.dominikdorn.javavienna.portal.adapter.out.meetupclient;

import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.adapter.out.meetupclient.MeetupAPIClient.MeetupEventWithRSVPs;
import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventRecordWithRSVPs;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class MeetupAPIClientAdapter implements MeetupClientPort {

  private final MeetupAPIClient client;

  public MeetupAPIClientAdapter(MeetupAPIClient client) {
    this.client = client;
  }

  @Override
  public List<EventRecord> getEvents() {
    return client.getEvents().stream()
        .map(EntityToDomainMapper::toEventRecord)
        .collect(Collectors.toList());
  }

  @Override
  public Optional<EventRecord> getEvent(String meetupEventId) {
    return client.getEvent(meetupEventId).map(v -> EntityToDomainMapper.toEventRecord(v));
  }

  @Override
  public Optional<EventRecordWithRSVPs> getEventWithRSVPs(String meetupId) {
    return client.getEventWithRSVPs(meetupId).map(v -> EntityToDomainMapper.toEventRecordWithRSVPs(v));
  }
}
