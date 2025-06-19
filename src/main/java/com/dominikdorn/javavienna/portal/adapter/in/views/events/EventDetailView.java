package com.dominikdorn.javavienna.portal.adapter.in.views.events;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.EventRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Route(value = "event", layout = MainLayout.class)
@PageTitle("Event Details")
@AnonymousAllowed
public class EventDetailView extends VerticalLayout implements HasUrlParameter<Long> {

    private final EventRepository eventRepository;
    private final TalkPort talkPort;
    private final SpeakerPort speakerPort;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("h:mm a");

    public EventDetailView(EventRepository eventRepository, TalkPort talkPort, SpeakerPort speakerPort) {
        this.eventRepository = eventRepository;
        this.talkPort = talkPort;
        this.speakerPort = speakerPort;
        
        addClassName(LumoUtility.Padding.LARGE);
        setSpacing(true);
        setSizeFull();
    }

    @Override
    public void setParameter(BeforeEvent event, Long eventId) {
        eventRepository.findById(eventId).ifPresentOrElse(
            eventEntity -> displayEvent(EntityToDomainMapper.toEventDraftRecord(eventEntity)),
            () -> {
                add(new H1("Event not found"));
                add(new Paragraph("The requested event could not be found."));
                add(new Button("Back to Events", e -> UI.getCurrent().navigate(EventsView.class)));
            }
        );
    }

    private void displayEvent(EventDraftRecord event) {
        // Header with back button
        HorizontalLayout header = new HorizontalLayout();
        Button backButton = new Button("Back to Events", new Icon(VaadinIcon.ARROW_LEFT));
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        backButton.addClickListener(e -> UI.getCurrent().navigate(EventsView.class));
        header.add(backButton);
        add(header);

        // Event title
        H1 title = new H1(event.title());
        title.addClassName(LumoUtility.Margin.Top.MEDIUM);
        add(title);

        // Date and time
        if (event.startDateTime() != null) {
            HorizontalLayout dateTime = new HorizontalLayout();
            dateTime.setAlignItems(Alignment.CENTER);
            
            Icon calendarIcon = new Icon(VaadinIcon.CALENDAR);
            calendarIcon.addClassName(LumoUtility.Margin.Right.SMALL);
            
            Span date = new Span(event.startDateTime().format(DATE_FORMATTER));
            date.addClassName(LumoUtility.FontWeight.MEDIUM);
            
            Icon clockIcon = new Icon(VaadinIcon.CLOCK);
            clockIcon.addClassNames(LumoUtility.Margin.Left.MEDIUM, LumoUtility.Margin.Right.SMALL);
            
            Span time = new Span(event.startDateTime().format(TIME_FORMATTER));
            time.addClassName(LumoUtility.FontWeight.MEDIUM);
            
            dateTime.add(calendarIcon, date, clockIcon, time);
            add(dateTime);
        }

        // Venue information
        if (event.venueId() != null) {
            HorizontalLayout venue = new HorizontalLayout();
            venue.setAlignItems(Alignment.CENTER);
            
            Icon locationIcon = new Icon(VaadinIcon.MAP_MARKER);
            locationIcon.addClassName(LumoUtility.Margin.Right.SMALL);
            
            Span venueText = new Span(event.venueId().equals("online") ? "Online Event" : "In-Person Event");
            venueText.addClassName(LumoUtility.FontWeight.MEDIUM);
            
            venue.add(locationIcon, venueText);
            add(venue);
        }

        // Talks and Speakers section
        List<TalkRecord> talks = event.id() != null ? talkPort.findByEventId(event.id()) : List.of();
        
        if (!talks.isEmpty()) {
            H2 talksHeader = new H2("Talks & Speakers");
            talksHeader.addClassName(LumoUtility.Margin.Top.LARGE);
            add(talksHeader);

            // Group speakers by ID for efficient lookup
            List<Long> allSpeakerIds = talks.stream()
                .flatMap(talk -> talk.speakerIds().stream())
                .distinct()
                .collect(Collectors.toList());
            
            Map<Long, SpeakerRecord> speakersById = speakerPort.findByIds(allSpeakerIds).stream()
                .collect(Collectors.toMap(SpeakerRecord::id, speaker -> speaker));

            // Display each talk
            VerticalLayout talksContainer = new VerticalLayout();
            talksContainer.setPadding(false);
            talksContainer.setSpacing(true);
            
            for (TalkRecord talk : talks) {
                Div talkCard = new Div();
                talkCard.addClassNames(
                    LumoUtility.Padding.MEDIUM,
                    LumoUtility.Border.ALL,
                    LumoUtility.BorderRadius.MEDIUM,
                    LumoUtility.Background.CONTRAST_5
                );
                
                H3 talkTitle = new H3(talk.title());
                talkTitle.addClassName(LumoUtility.Margin.NONE);
                talkCard.add(talkTitle);
                
                if (talk.description() != null && !talk.description().isEmpty()) {
                    Paragraph talkDescription = new Paragraph(talk.description());
                    talkDescription.addClassName(LumoUtility.TextColor.SECONDARY);
                    talkCard.add(talkDescription);
                }
                
                // Display speakers for this talk
                if (!talk.speakerIds().isEmpty()) {
                    HorizontalLayout speakers = new HorizontalLayout();
                    speakers.setAlignItems(Alignment.CENTER);
                    speakers.addClassName(LumoUtility.Margin.Top.SMALL);
                    
                    Icon speakerIcon = new Icon(VaadinIcon.USER);
                    speakerIcon.addClassName(LumoUtility.Margin.Right.SMALL);
                    speakers.add(speakerIcon);
                    
                    List<String> speakerNames = talk.speakerIds().stream()
                        .map(speakersById::get)
                        .filter(speaker -> speaker != null)
                        .map(speaker -> {
                            String name = speaker.name();
                            if (speaker.company() != null && !speaker.company().isEmpty()) {
                                name += " (" + speaker.company() + ")";
                            }
                            return name;
                        })
                        .collect(Collectors.toList());
                    
                    Span speakersText = new Span(String.join(", ", speakerNames));
                    speakers.add(speakersText);
                    
                    talkCard.add(speakers);
                }
                
                if (talk.durationMinutes() != null && talk.durationMinutes() > 0) {
                    HorizontalLayout duration = new HorizontalLayout();
                    duration.setAlignItems(Alignment.CENTER);
                    duration.addClassName(LumoUtility.Margin.Top.SMALL);
                    
                    Icon durationIcon = new Icon(VaadinIcon.TIME_FORWARD);
                    durationIcon.addClassName(LumoUtility.Margin.Right.SMALL);
                    
                    Span durationText = new Span(talk.durationMinutes() + " minutes");
                    duration.add(durationIcon, durationText);
                    
                    talkCard.add(duration);
                }
                
                talksContainer.add(talkCard);
            }
            
            add(talksContainer);
        }

        // Event description
        if (event.description() != null && !event.description().isEmpty()) {
            H2 descriptionHeader = new H2("About this Event");
            descriptionHeader.addClassName(LumoUtility.Margin.Top.LARGE);
            add(descriptionHeader);
            
            // Parse description as HTML-like content
            Div descriptionDiv = new Div();
            descriptionDiv.getElement().setProperty("innerHTML", event.description());
            descriptionDiv.addClassNames(
                LumoUtility.Padding.MEDIUM,
                LumoUtility.Background.CONTRAST_5,
                LumoUtility.BorderRadius.MEDIUM
            );
            add(descriptionDiv);
        }

        // Meetup link if available
        if (event.meetupEventUrl() != null && !event.meetupEventUrl().isEmpty()) {
            HorizontalLayout meetupLink = new HorizontalLayout();
            meetupLink.addClassName(LumoUtility.Margin.Top.LARGE);
            
            Button viewOnMeetup = new Button("View on Meetup", new Icon(VaadinIcon.EXTERNAL_LINK));
            viewOnMeetup.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            viewOnMeetup.addClickListener(e -> {
                UI.getCurrent().getPage().open(event.meetupEventUrl(), "_blank");
            });
            
            meetupLink.add(viewOnMeetup);
            add(meetupLink);
        }
    }
}