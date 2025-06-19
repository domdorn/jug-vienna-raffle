package com.dominikdorn.javavienna.portal.adapter.in.views.events;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.EventRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Route(value = "events", layout = MainLayout.class)
@PageTitle("Events")
@AnonymousAllowed
public class EventsView extends VerticalLayout {

    private final EventDraftPort eventDraftPort;
    private final TalkPort talkPort;
    private final EventRepository eventRepository;

    public EventsView(EventDraftPort eventDraftPort, TalkPort talkPort, EventRepository eventRepository) {
        this.eventDraftPort = eventDraftPort;
        this.talkPort = talkPort;
        this.eventRepository = eventRepository;
        
        addClassName(LumoUtility.Padding.LARGE);
        setSpacing(true);
        setSizeFull();
        
        H2 title = new H2("Events");
        title.addClassNames(LumoUtility.Margin.Bottom.MEDIUM, LumoUtility.Margin.Top.NONE);
        add(title);
        
        loadAndDisplayEvents();
    }

    private void loadAndDisplayEvents() {
        // Get all events from the database (both imported and created)
        List<EventDraftRecord> allEvents = eventRepository.findAll().stream()
            .map(EntityToDomainMapper::toEventDraftRecord)
            .filter(event -> event.startDateTime() != null)
            .sorted((a, b) -> b.startDateTime().compareTo(a.startDateTime())) // Newest first
            .collect(Collectors.toList());
        
        // Group events by year
        TreeMap<Integer, List<EventDraftRecord>> eventsByYear = allEvents.stream()
            .collect(Collectors.groupingBy(
                event -> event.startDateTime().getYear(),
                TreeMap::new,
                Collectors.toList()
            ));
        
        // Create sections for each year (newest year first)
        eventsByYear.descendingMap().forEach((year, events) -> {
            VerticalLayout yearSection = createYearSection(year, events);
            add(yearSection);
        });
    }
    
    private VerticalLayout createYearSection(Integer year, List<EventDraftRecord> events) {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);
        section.setSpacing(true);
        section.setWidthFull();
        
        // Year headline
        H3 yearTitle = new H3(String.valueOf(year));
        yearTitle.addClassNames(
            LumoUtility.Margin.Top.LARGE, 
            LumoUtility.Margin.Bottom.MEDIUM,
            LumoUtility.FontSize.XLARGE
        );
        section.add(yearTitle);
        
        // Create rows of events (2-4 per row depending on screen size)
        HorizontalLayout currentRow = null;
        int eventsInRow = 0;
        
        for (EventDraftRecord event : events) {
            if (currentRow == null || eventsInRow >= 4) {
                currentRow = new HorizontalLayout();
                currentRow.setWidthFull();
                currentRow.setSpacing(true);
                currentRow.addClassNames(
                    LumoUtility.Margin.Bottom.MEDIUM,
                    LumoUtility.Gap.MEDIUM
                );
                section.add(currentRow);
                eventsInRow = 0;
            }
            
            // Get talks for this event
            List<TalkRecord> talks = event.id() != null ? talkPort.findByEventId(event.id()) : List.of();
            
            EventTileComponent tile = new EventTileComponent(event, talks);
            currentRow.add(tile);
            eventsInRow++;
        }
        
        return section;
    }
}