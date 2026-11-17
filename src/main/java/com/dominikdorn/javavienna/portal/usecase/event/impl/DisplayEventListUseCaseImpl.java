package com.dominikdorn.javavienna.portal.usecase.event.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.EventListQueryPort;
import com.dominikdorn.javavienna.portal.usecase.event.DisplayEventListUseCase;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventListViewData;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventListViewData.EventListItem;

@Service
@Transactional(readOnly = true)
public class DisplayEventListUseCaseImpl implements DisplayEventListUseCase {

  private final EventListQueryPort eventListQueryPort;

  public DisplayEventListUseCaseImpl(EventListQueryPort eventListQueryPort) {
    this.eventListQueryPort = eventListQueryPort;
  }

  @Override
  public EventListViewData execute(Input input) {
    // Fetch events based on filter - now in optimized queries!
    List<EventListQueryPort.EventListItem> events =
        switch (input.filter()) {
          case ALL -> eventListQueryPort.findAllPublishedEventsWithDetails();
          case UPCOMING -> eventListQueryPort.findUpcomingPublishedEventsWithDetails();
          case PAST -> eventListQueryPort.findPastPublishedEventsWithDetails();
        };

    // Transform to view data - direct mapping!
    List<EventListItem> eventItems =
        events.stream()
            .map(
                event ->
                    new EventListItem(
                        event.id(),
                        event.title(),
                        event.description(),
                        event.startDateTime(),
                        event.duration(),
                        event.venueType(),
                        event.meetupEventUrl(),
                        event.isUpcoming(),
                        event.talkCount(),
                        event.speakerCount(),
                        event.speakerNames(),
                        event.talkTitles(),
                        event.hasPrizes()))
            .toList();

    // Count events by type
    int upcomingCount = (int) eventItems.stream().filter(EventListItem::isUpcoming).count();
    int pastCount = eventItems.size() - upcomingCount;

    return new EventListViewData(eventItems, eventItems.size(), upcomingCount, pastCount);
  }
}
