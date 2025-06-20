package com.dominikdorn.javavienna.portal.adapter.in.views.events;

import com.dominikdorn.javavienna.portal.adapter.in.views.MainLayout;
import com.dominikdorn.javavienna.portal.port.in.EventApplicationService;
import com.dominikdorn.javavienna.portal.port.in.EventApplicationService.EventWithDetails;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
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

@Route(value = "event", layout = MainLayout.class)
@PageTitle("Event Details")
@AnonymousAllowed
public class EventDetailView extends VerticalLayout implements HasUrlParameter<Long> {

    private final EventApplicationService eventApplicationService;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("h:mm a");

    public EventDetailView(EventApplicationService eventApplicationService) {
        this.eventApplicationService = eventApplicationService;
        
        addClassName(LumoUtility.Padding.LARGE);
        setSpacing(true);
        setSizeFull();
    }

    @Override
    public void setParameter(BeforeEvent event, Long eventId) {
        eventApplicationService.getEventWithDetails(eventId).ifPresentOrElse(
            this::displayEventWithDetails,
            () -> {
                add(new H1("Event not found"));
                add(new Paragraph("The requested event could not be found."));
                add(new Button("Back to Events", e -> UI.getCurrent().navigate(EventsView.class)));
            }
        );
    }

    private void displayEventWithDetails(EventWithDetails eventWithDetails) {
        EventDraftRecord event = eventWithDetails.event();
        List<TalkRecord> talks = eventWithDetails.talks();
        Map<Long, SpeakerRecord> speakersById = eventWithDetails.speakersById();
        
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
        if (!talks.isEmpty()) {
            H2 talksHeader = new H2("Talks & Speakers");
            talksHeader.addClassName(LumoUtility.Margin.Top.LARGE);
            add(talksHeader);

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
                    VerticalLayout speakersSection = new VerticalLayout();
                    speakersSection.setPadding(false);
                    speakersSection.setSpacing(false);
                    speakersSection.addClassName(LumoUtility.Margin.Top.SMALL);
                    
                    for (Long speakerId : talk.speakerIds()) {
                        SpeakerRecord speaker = speakersById.get(speakerId);
                        if (speaker != null) {
                            HorizontalLayout speakerInfo = new HorizontalLayout();
                            speakerInfo.setAlignItems(Alignment.CENTER);
                            speakerInfo.addClassName(LumoUtility.Margin.Top.XSMALL);
                            
                            Icon speakerIcon = new Icon(VaadinIcon.USER);
                            speakerIcon.addClassName(LumoUtility.Margin.Right.SMALL);
                            speakerInfo.add(speakerIcon);
                            
                            String displayName = speaker.name();
                            if (speaker.company() != null && !speaker.company().isEmpty()) {
                                displayName += " (" + speaker.company() + ")";
                            }
                            Span speakerName = new Span(displayName);
                            speakerName.addClassName(LumoUtility.FontWeight.MEDIUM);
                            speakerInfo.add(speakerName);
                            
                            // Add social links
                            if (speaker.linkedinUrl() != null && !speaker.linkedinUrl().isEmpty()) {
                                Button linkedinButton = new Button(new Icon(VaadinIcon.LINK));
                                linkedinButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
                                linkedinButton.setTooltipText("LinkedIn");
                                linkedinButton.addClickListener(e -> {
                                    UI.getCurrent().getPage().open(speaker.linkedinUrl(), "_blank");
                                });
                                speakerInfo.add(linkedinButton);
                            }
                            
                            if (speaker.twitterHandle() != null && !speaker.twitterHandle().isEmpty()) {
                                Button twitterButton = new Button(new Icon(VaadinIcon.TWITTER));
                                twitterButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
                                twitterButton.setTooltipText("Twitter");
                                String twitterUrl = speaker.twitterHandle().startsWith("@") ? 
                                    "https://twitter.com/" + speaker.twitterHandle().substring(1) :
                                    "https://twitter.com/" + speaker.twitterHandle();
                                twitterButton.addClickListener(e -> {
                                    UI.getCurrent().getPage().open(twitterUrl, "_blank");
                                });
                                speakerInfo.add(twitterButton);
                            }
                            
                            if (speaker.githubHandle() != null && !speaker.githubHandle().isEmpty()) {
                                Button githubButton = new Button(new Icon(VaadinIcon.CODE));
                                githubButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
                                githubButton.setTooltipText("GitHub");
                                githubButton.addClickListener(e -> {
                                    UI.getCurrent().getPage().open("https://github.com/" + speaker.githubHandle(), "_blank");
                                });
                                speakerInfo.add(githubButton);
                            }
                            
                            if (speaker.websiteUrl() != null && !speaker.websiteUrl().isEmpty()) {
                                Button websiteButton = new Button(new Icon(VaadinIcon.GLOBE));
                                websiteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
                                websiteButton.setTooltipText("Website");
                                websiteButton.addClickListener(e -> {
                                    UI.getCurrent().getPage().open(speaker.websiteUrl(), "_blank");
                                });
                                speakerInfo.add(websiteButton);
                            }
                            
                            speakersSection.add(speakerInfo);
                        }
                    }
                    
                    talkCard.add(speakersSection);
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
                
                // Add resource links
                HorizontalLayout resourceLinks = new HorizontalLayout();
                resourceLinks.setAlignItems(Alignment.CENTER);
                resourceLinks.addClassName(LumoUtility.Margin.Top.SMALL);
                boolean hasResources = false;
                
                if (talk.slidesUrl() != null && !talk.slidesUrl().isEmpty()) {
                    Button slidesButton = new Button("Slides", new Icon(VaadinIcon.PRESENTATION));
                    slidesButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                    slidesButton.addClickListener(e -> {
                        UI.getCurrent().getPage().open(talk.slidesUrl(), "_blank");
                    });
                    resourceLinks.add(slidesButton);
                    hasResources = true;
                }
                
                if (talk.sourceCodeUrl() != null && !talk.sourceCodeUrl().isEmpty()) {
                    Button codeButton = new Button("Source Code", new Icon(VaadinIcon.CODE));
                    codeButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                    codeButton.addClickListener(e -> {
                        UI.getCurrent().getPage().open(talk.sourceCodeUrl(), "_blank");
                    });
                    resourceLinks.add(codeButton);
                    hasResources = true;
                }
                
                if (talk.videoUrl() != null && !talk.videoUrl().isEmpty()) {
                    Button videoButton = new Button("Video", new Icon(VaadinIcon.MOVIE));
                    videoButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
                    videoButton.addClickListener(e -> {
                        UI.getCurrent().getPage().open(talk.videoUrl(), "_blank");
                    });
                    resourceLinks.add(videoButton);
                    hasResources = true;
                }
                
                if (hasResources) {
                    talkCard.add(resourceLinks);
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