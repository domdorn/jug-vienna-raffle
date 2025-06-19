package com.dominikdorn.javavienna.portal.adapter.out.meetupclient;

import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.adapter.out.meetupclient.mapper.MeetupApiToDomainMapper;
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
        .map(MeetupApiToDomainMapper::toEventRecord)
        .collect(Collectors.toList());
  }

  @Override
  public Optional<EventRecord> getEvent(String meetupEventId) {
    return client.getEvent(meetupEventId).map(v -> MeetupApiToDomainMapper.toEventRecord(v));
  }

  @Override
  public Optional<EventRecordWithRSVPs> getEventWithRSVPs(String meetupId) {
    return client.getEventWithRSVPs(meetupId).map(v -> MeetupApiToDomainMapper.toEventRecordWithRSVPs(v));
  }
  
  @Override
  public String getCurrentUser() {
    return client.getMe().toString();
  }
  
  @Override
  public String getCurrentUserInGroup() {
    return client.getMeInGroup();
  }
  
  @Override
  public String getCurrentUserGroups() {
    return client.getMyGroups();
  }
  
  @Override
  public String executeLegacyQuery(String query) {
    return client.legacyQuery(query);
  }
  
  @Override
  public String executeNewQuery(String query) {
    return client.queryNew(query);
  }
}
